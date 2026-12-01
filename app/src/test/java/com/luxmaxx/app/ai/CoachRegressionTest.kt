package com.luxmaxx.app.ai

import com.luxmaxx.app.data.*
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class CoachRegressionTest {
    private val day = SavedWorkoutDay("Плечи", listOf(SavedPlannedExercise("Махи", 3, 8, 12)))

    private fun response(content: String?, tool: Pair<String, String>? = null): Completion {
        val message = buildJsonObject {
            put("content", content)
            if (tool != null) put("tool_calls", buildJsonArray {
                add(buildJsonObject { put("function", buildJsonObject {
                    put("name", tool.first)
                    put("arguments", tool.second)
                }) })
            })
        }
        return Completion.from(buildJsonObject {
            put("choices", buildJsonArray { add(buildJsonObject { put("message", message) }) })
        })
    }

    @Test fun existingBlankRepliesDoNotPoisonNextTurn() {
        val old = listOf(ChatMessage("user", "План"), ChatMessage("assistant", "Текст"),
            ChatMessage("user", "Измени план"), ChatMessage("assistant", "  \n"), ChatMessage("user", "Добавь день"))
        assertEquals(listOf(old[0], old[1], ChatMessage("user", "Измени план\n\nДобавь день")), CoachProtocol.history(old))
        assertEquals(5, old.size)
    }

    @Test fun latestUserRequestSurvivesLongHistory() {
        val old = (0..200).map { ChatMessage(if (it % 2 == 0) "user" else "assistant", "Текст $it") }
        val result = CoachProtocol.history(old)
        assertEquals(old.last(), result.last())
        assertEquals("user", result.first().role)
        assertTrue(result.size <= 48)
    }

    @Test fun retriesBlankOnceAndKeepsTheActualAnswer() = runBlocking {
        var count = 0
        val answer = readCoachAnswer(false) { if (++count == 1) response("  ") else response("Ответ") }
        assertEquals(2, count)
        assertEquals("Ответ", answer.text)
    }

    @Test fun repeatedEmptyContentProducesAnError() {
        var count = 0
        assertThrows(DeepSeekException::class.java) {
            runBlocking { readCoachAnswer(false) { count++; response(null) } }
        }
        assertEquals(2, count)
    }

    @Test fun addToolWithNullTextSurvivesRestartAndAppendsExactlyOnce() {
        val args = Json.encodeToString(SavedWorkoutDay.serializer(), day)
        val answer = response(null, "add_workout" to args).toCoachAnswer(true)
        assertTrue(answer.text.isNotBlank())
        val original = SavedProgram("План", "", listOf(day))
        val old = AppData(customProgram = original, coachProposal = answer.proposal)
        val restored = Json.decodeFromString(AppData.serializer(), Json.encodeToString(AppData.serializer(), old))
        val applied = restored.applyCoachProposal(listOf(day.name))
        assertEquals(original, applied.customProgram)
        assertEquals(listOf(day.copy(name = "Плечи (2)")), applied.extraWorkoutDays)
        assertNull(applied.coachProposal)
        assertEquals(applied, applied.applyCoachProposal(emptyList()))
    }

    @Test fun addingToGeneratedPlanPreservesSettingsAndExistingExtraDays() {
        val old = AppData(profile = Profile(), trainAtHome = true, extraWorkoutDays = listOf(day),
            coachProposal = CoachProposal.Add(day.copy(name = "Ноги")))
        val result = old.applyCoachProposal(listOf("А", "Б", day.name))
        assertNull(result.customProgram)
        assertEquals(old.profile, result.profile)
        assertTrue(result.trainAtHome)
        assertEquals(listOf("Плечи", "Ноги"), result.extraWorkoutDays.map { it.name })
    }

    @Test fun replacementStillWorksAndRejectsInvalidExercises() {
        val plan = SavedProgram("Мой план", "", listOf(day))
        val answer = response("", "replace_training_plan" to Json.encodeToString(SavedProgram.serializer(), plan)).toCoachAnswer(false)
        assertEquals(plan, AppData(coachProposal = answer.proposal).applyCoachProposal(emptyList()).customProgram)
        assertThrows(DeepSeekException::class.java) {
            response(null, "add_workout" to """{"name":"День","exercises":[]}""").toCoachAnswer(true)
        }
        assertThrows(DeepSeekException::class.java) { response("Уже добавлено").toCoachAnswer(true) }
    }
}
