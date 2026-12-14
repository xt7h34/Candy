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
import androidx.compose.ui.graphics.Path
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

    // sized like the old three-dots bubble (about 64 x 33 dp), not bigger
    Canvas(modifier.size(if (heart) 68.dp else 72.dp, if (heart) 58.dp else 35.dp)) {
        // read while drawing, so only this little picture is redrawn as the dots change
        val alphas = if (animated) floatArrayOf(a0.value, a1.value, a2.value) else floatArrayOf(1f, 0.6f, 0.35f)
        if (heart) drawHeartBubble(bubble, dot, alphas) else drawPillBubble(bubble, dot, alphas)
    }
}

private fun DrawScope.drawPillBubble(bubble: Color, dot: Color, alphas: FloatArray) {
    val u = density * 0.78f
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

/** A full, soft heart: two round lobes and a rounded point at the bottom (width 1, about 0.85 high, centred on 0). */
private fun softHeart(w: Float): Path = Path().apply {
    moveTo(0f, -0.30f * w)
    cubicTo(-0.10f * w, -0.50f * w, -0.50f * w, -0.50f * w, -0.50f * w, -0.15f * w)
    cubicTo(-0.50f * w, 0.12f * w, -0.20f * w, 0.27f * w, 0f, 0.42f * w)
    cubicTo(0.20f * w, 0.27f * w, 0.50f * w, 0.12f * w, 0.50f * w, -0.15f * w)
    cubicTo(0.50f * w, -0.50f * w, 0.10f * w, -0.50f * w, 0f, -0.30f * w)
    close()
}

private fun DrawScope.drawHeartBubble(bubble: Color, dot: Color, alphas: FloatArray) {
    val u = density
    val w = 56 * u
    val cx = 36 * u
    val cy = 28.5f * u
    // the heart, with its corners rounded by an outline of the same colour
    withTransform({ translate(cx, cy) }) {
        val p = softHeart(w)
        drawPath(p, bubble)
        drawPath(p, bubble, style = Stroke(width = 5 * u, join = StrokeJoin.Round))
    }
    drawCircle(bubble, 5.5f * u, Offset(13.5f * u, 44f * u))
    drawCircle(bubble, 2.4f * u, Offset(6.5f * u, 52f * u))
    for (i in 0 until 3) {
        drawCircle(dot.copy(alpha = dot.alpha * alphas[i]), 3.8f * u, Offset(cx + (i - 1) * 12f * u, cy - 2.5f * u))
    }
}
