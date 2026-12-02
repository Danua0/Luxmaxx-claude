import { writeFileSync } from 'node:fs';
import { palette } from './.matcha/matchaPalettes.generated.ts';

// Compose consumes the checked-in palette; an Android build works offline from npm.
const roles = {
  bg: ['neutral', 95],
  surface1: ['neutral', 100],
  surface2: ['neutral', 95],
  stroke: ['neutral', 85],
  textHi: ['neutral', 20],
  textLo: ['neutral', 30],
  accent: ['neutral', 20],
  accent2: ['teal', 35],
  accent3: ['teal', 50],
  onAccent: ['neutral', 100],
  green: ['green', 30],
  blue: ['blue', 50],
  violet: ['purple', 50],
  red: ['red', 35],
};

const lines = Object.entries(roles).map(([role, [family, stop]]) => {
  const hex = palette[family].light[stop].slice(1).toUpperCase();
  return `    ${role} = Color(0xFF${hex}),`;
});
const target = new URL('../../app/src/main/java/com/luxmaxx/app/ui/theme/AstryxMatcha.kt', import.meta.url);
writeFileSync(target, `// Generated from Astryx Matcha. Run npm run sync in design/astryx to update.
package com.luxmaxx.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

internal val AstryxMatcha = Palette(
    theme = AppTheme.ASTRYX_MATCHA,
    light = true,
${lines.join('\n')}
    blobs = emptyList(),
    display = FontFamily.Serif,
    numbers = ManropeFamily,
)
`);
