package com.candy

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp

/**
 * The "…" bubble shown while the other person writes: a round (pill) thought bubble or a heart one,
 * both with the two little circles of a thought bubble. [bubble] and [dot] come from the chat's theme.
 */
@Composable
fun TypingBubbleView(
    shape: String,
    bubble: Color,
    dot: Color,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
) {
    val heart = shape == "heart"
    val transition = rememberInfiniteTransition(label = "typing")
    val a0 = transition.animateFloat(0.3f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse, StartOffset(0)), label = "d0")
    val a1 = transition.animateFloat(0.3f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse, StartOffset(160)), label = "d1")
    val a2 = transition.animateFloat(0.3f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse, StartOffset(320)), label = "d2")

    Canvas(modifier.size(if (heart) 84.dp else 92.dp, if (heart) 72.dp else 44.dp)) {
        // read while drawing, so only this little picture is redrawn as the dots change
        val alphas = if (animated) floatArrayOf(a0.value, a1.value, a2.value) else floatArrayOf(1f, 0.6f, 0.35f)
        if (heart) drawHeartBubble(bubble, dot, alphas) else drawPillBubble(bubble, dot, alphas)
    }
}

private fun DrawScope.drawPillBubble(bubble: Color, dot: Color, alphas: FloatArray) {
    val u = density
    val left = 8 * u
    val w = 84 * u
    val h = 40 * u
    drawRoundRect(bubble, Offset(left, 0f), Size(w, h), CornerRadius(20 * u, 20 * u))
    drawCircle(bubble, 6.2f * u, Offset(left + 3.7f * u, h - 7.2f * u))
    drawCircle(bubble, 2.9f * u, Offset(left - 5.1f * u, h + 1f * u))
    val cx = left + w / 2f
    val cy = h / 2f
    for (i in 0 until 3) {
        drawCircle(dot.copy(alpha = dot.alpha * alphas[i]), 4.7f * u, Offset(cx + (i - 1) * 14.4f * u, cy))
    }
}

private fun DrawScope.drawHeartBubble(bubble: Color, dot: Color, alphas: FloatArray) {
    val u = density
    val s = 74 * u
    // the heart, with its corners rounded by a stroke of the same colour
    withTransform({ translate(42 * u, 35 * u) }) {
        val p = heartPath(s * 0.94f)
        drawPath(p, bubble)
        drawPath(p, bubble, style = Stroke(width = 6 * u, join = StrokeJoin.Round))
    }
    drawCircle(bubble, 8.5f * u, Offset(25.3f * u, 50.8f * u))
    drawCircle(bubble, 3.3f * u, Offset(15.5f * u, 62f * u))
    for (i in 0 until 3) {
        drawCircle(dot.copy(alpha = dot.alpha * alphas[i]), 4.9f * u, Offset(42 * u + (i - 1) * 15.5f * u, 30 * u))
    }
}
