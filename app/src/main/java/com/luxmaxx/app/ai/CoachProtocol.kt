package com.luxmaxx.app.ai

import com.luxmaxx.app.data.*
import kotlinx.serialization.json.*

internal object CoachProtocol {
    private val json = Json { ignoreUnknownKeys = true }

    private val exercise = """{"type":"object","properties":{"name":{"type":"string"},"sets":{"type":"integer"},"repMin":{"type":"integer"},"repMax":{"type":"integer"},"tip":{"type":"string"}},"required":["name","sets","repMin","repMax"]}"""
    private val day = """{"type":"object","properties":{"name":{"type":"string"},"exercises":{"type":"array","items":$exercise}},"required":["name","exercises"]}"""
    private val program = """{"type":"object","properties":{"title":{"type":"string"},"description":{"type":"string"},"days":{"type":"array","items":$day}},"required":["title","description","days"]}"""

    val tools = json.parseToJsonElement("""[
        {"type":"function","function":{"name":"add_workout","description":"Предложить добавить одну тренировку в список. Остальные дни сохраняются.","parameters":$day}},
        {"type":"function","function":{"name":"replace_training_plan","description":"Предложить заменить программу целиком по явному запросу.","parameters":$program}}
    ]""").jsonArray

    fun history(chat: List<ChatMessage>): List<ChatMessage> {
        val recent = mutableListOf<ChatMessage>()
        var remaining = 48000
        for (item in chat.asReversed()) {
            if (item.role !in setOf("assistant", "user") || item.content.isBlank()) continue
            if (recent.isNotEmpty() && (recent.size >= 48 || item.content.length > remaining)) break
            recent += ChatMessage(item.role, item.content)
            remaining -= item.content.length
        }
        return recent.asReversed().dropWhile { it.role != "user" }.fold(mutableListOf<ChatMessage>()) { turns, item ->
            if (turns.lastOrNull()?.role == item.role) {
                val last = turns.removeAt(turns.lastIndex)
                turns += last.copy(content = last.content + "\n\n" + item.content)
            } else turns += item
            turns
        }
    }

    fun proposal(function: JsonObject): CoachProposal {
        try {
            val args = function.getValue("arguments").jsonPrimitive.content
            return when (function.getValue("name").jsonPrimitive.content) {
                "add_workout" -> CoachProposal.Add(validate(json.decodeFromString<SavedWorkoutDay>(args)))
                "replace_training_plan" -> {
                    val plan = json.decodeFromString<SavedProgram>(args)
                    require(plan.title.isNotBlank() && plan.days.size in 1..7)
                    val days = plan.days.map(::validate)
                    require(days.distinctBy { it.name.lowercase() }.size == days.size)
                    CoachProposal.Replace(plan.copy(days = days))
                }
                else -> error("Unknown tool")
            }
        } catch (e: Exception) {
            throw DeepSeekException("Тренер прислал неполный план. Нажми «Повторить запрос».")
        }
    }

    private fun validate(day: SavedWorkoutDay): SavedWorkoutDay {
        require(day.name.isNotBlank() && day.exercises.size in 1..40)
        require(day.exercises.all { it.name.isNotBlank() && it.sets in 1..50 && it.repMin > 0 && it.repMax >= it.repMin })
        return day.copy(name = day.name.trim())
    }
}

data class CoachAnswer(val text: String, val proposal: CoachProposal? = null)

internal suspend fun readCoachAnswer(forceAdd: Boolean, request: suspend () -> Completion): CoachAnswer {
    val first = request()
    return (if (first.isEmpty) request() else first).toCoachAnswer(forceAdd)
}

internal data class Completion(val text: String, val calls: List<JsonElement>) {
    val isEmpty get() = text.isBlank() && calls.isEmpty()

    fun toCoachAnswer(forceAdd: Boolean): CoachAnswer {
        if (isEmpty) throw DeepSeekException("DeepSeek дважды вернул пустой ответ. Нажми «Повторить запрос».")
        if (calls.isEmpty() && !forceAdd) return CoachAnswer(text)
        if (calls.size != 1) throw DeepSeekException("Не удалось получить одну тренировку. Повтори запрос для одного дня.")
        val proposal = CoachProtocol.proposal(calls.single().jsonObject.getValue("function").jsonObject)
        if (forceAdd && proposal !is CoachProposal.Add) throw DeepSeekException("Не удалось добавить тренировку. Повтори запрос.")
        val label = when (proposal) {
            is CoachProposal.Add -> "Подготовил тренировку «${proposal.day.name}». Проверь упражнения и нажми «Добавить»."
            is CoachProposal.Replace -> "Подготовил программу «${proposal.program.title}». Проверь её перед применением."
        }
        return CoachAnswer(label, proposal)
    }

    companion object {
        fun from(root: JsonObject): Completion {
            val choice = root["choices"]?.jsonArray?.firstOrNull()?.jsonObject
                ?: throw DeepSeekException("DeepSeek не вернул сообщение. Повтори запрос.")
            if (choice["finish_reason"]?.jsonPrimitive?.contentOrNull == "length")
                throw DeepSeekException("Ответ не поместился. Попроси более короткий ответ или одну тренировку.")
            val msg = choice["message"]?.jsonObject ?: throw DeepSeekException("В ответе DeepSeek нет сообщения.")
            return Completion((msg["content"] as? JsonPrimitive)?.contentOrNull.orEmpty().trim(),
                (msg["tool_calls"] as? JsonArray).orEmpty())
        }
    }
}

internal fun AppData.applyCoachProposal(existingNames: List<String>): AppData {
    return when (val proposal = coachProposal) {
        null -> this
        is CoachProposal.Replace -> copy(customProgram = proposal.program, extraWorkoutDays = emptyList(),
            profile = profile?.copy(trainingDays = proposal.program.days.size.coerceIn(2, 6)), coachProposal = null)
        is CoachProposal.Add -> {
            val day = proposal.day
            val name = generateSequence(1) { it + 1 }.map { if (it == 1) day.name else "${day.name} ($it)" }
                .first { candidate -> existingNames.none { it.equals(candidate, ignoreCase = true) } }
            copy(extraWorkoutDays = extraWorkoutDays + day.copy(name = name), coachProposal = null)
        }
    }
}
