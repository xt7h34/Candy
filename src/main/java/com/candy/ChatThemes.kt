package com.candy

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource

/**
 * The look of one chat: the colour of your bubbles, and a tint that fades from the top.
 * Both people see the same one. Null means "use the app's own colours".
 */
class ChatTheme(
    val id: String, val label: Int, val mine: Color?, val onMine: Color?, val tint: Color?,
    /** Optional: the other person's bubble + its text, and the page colour (light / dark mode). */
    val other: Color? = null, val onOther: Color? = null, val bg: Color? = null, val bgDark: Color? = null,
)

val ChatThemes = listOf(
    ChatTheme("default", R.string.theme_default, null, null, null),
    ChatTheme("rose", R.string.theme_rose, Color(0xFFD94668), Color.White, Color(0xFFD94668)),
    ChatTheme("ocean", R.string.theme_ocean, Color(0xFF1E88E5), Color.White, Color(0xFF1E88E5)),
    ChatTheme("forest", R.string.theme_forest, Color(0xFF2E7D32), Color.White, Color(0xFF2E7D32)),
    ChatTheme("sunset", R.string.theme_sunset, Color(0xFFEF6C00), Color.White, Color(0xFFEF6C00)),
    ChatTheme("violet", R.string.theme_violet, Color(0xFF7C4DFF), Color.White, Color(0xFF7C4DFF)),
    ChatTheme("gold", R.string.theme_gold, Color(0xFFB8860B), Color.White, Color(0xFFE9C98F)),
    ChatTheme("mono", R.string.theme_mono, Color(0xFF455A64), Color.White, Color(0xFF90A4AE)),
    // Citrus: orange + lemon on warm cream, lime bubbles for the other side
    ChatTheme("citrus", R.string.theme_citrus, Color(0xFFF6A53A), Color(0xFF3B2410), Color(0xFFF7D84A),
        other = Color(0xFFE6F0BE), onOther = Color(0xFF2F3E14), bg = Color(0xFFFFF8E6), bgDark = Color(0xFF241C0E)),
    // Valentine: #F84973 + #611738
    ChatTheme("valentine", R.string.theme_valentine, Color(0xFFF84973), Color.White, Color(0xFFF84973),
        other = Color(0xFF611738), onOther = Color.White, bg = Color(0xFFFFF0F4), bgDark = Color(0xFF2A0F1C)),
    // Eight ball: #CA97E3 + #1A0E5C
    ChatTheme("eightball", R.string.theme_eightball, Color(0xFFCA97E3), Color(0xFF1A0E5C), Color(0xFFCA97E3),
        other = Color(0xFF1A0E5C), onOther = Color.White, bg = Color(0xFFF7EFFC), bgDark = Color(0xFF140B3A)),
)

fun chatThemeOf(id: String): ChatTheme = ChatThemes.firstOrNull { it.id == id } ?: ChatThemes[0]

/** The quick choices for disappearing messages. Anything from 1 minute to 30 days can be typed in too. */
val DisappearPresets = listOf(60_000L, 300_000L, 3_600_000L, 86_400_000L, 604_800_000L)

/** "5 min", "2 hours", "3 days", or "Off". */
@Composable
fun durationText(ms: Long): String = when {
    ms <= 0L -> stringResource(R.string.cs_off)
    ms % 86_400_000L == 0L -> stringResource(R.string.dur_days, (ms / 86_400_000L).toInt())
    ms % 3_600_000L == 0L -> stringResource(R.string.dur_hours, (ms / 3_600_000L).toInt())
    else -> stringResource(R.string.dur_minutes, (ms / 60_000L).toInt())
}
