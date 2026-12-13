package com.candy

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The drawings behind a themed chat: hearts for Valentine, fruit with little faces for Citrus,
 * eight balls and outlined hearts for Eight Ball. Drawn with the canvas (no image files), faint enough
 * that the messages stay easy to read, and they float very slowly unless the phone's animations are off.
 */
private const val K_HEART = 0
private const val K_HEART_LINE = 1
private const val K_ORANGE = 2
private const val K_ORANGE_SLICE = 3
private const val K_LEMON = 4
private const val K_LEMON_SLICE = 5
private const val K_LIME_SLICE = 6
private const val K_SPARK = 7
private const val K_FLOWER = 8
private const val K_BALL = 9
private const val K_DOT = 10

/** x and y are fractions of the screen, size is in dp, rot in degrees; alt picks the second (small / light) colour. */
private class Deco(val kind: Int, val x: Float, val y: Float, val size: Float, val rot: Float = 0f, val alt: Boolean = false)

private val ValentineArt = listOf(
    Deco(K_HEART, 0.12f, 0.05f, 64f, -14f), Deco(K_HEART, 0.60f, 0.03f, 44f, 12f, true), Deco(K_HEART, 0.90f, 0.09f, 58f, 20f),
    Deco(K_HEART, 0.34f, 0.16f, 24f, -8f, true), Deco(K_HEART, 0.74f, 0.22f, 36f, -18f), Deco(K_HEART, 0.05f, 0.30f, 52f, 12f),
    Deco(K_HEART, 0.48f, 0.36f, 70f, -10f), Deco(K_HEART, 0.92f, 0.42f, 30f, 14f, true), Deco(K_HEART, 0.22f, 0.48f, 34f, -20f),
    Deco(K_HEART, 0.70f, 0.55f, 58f, 8f), Deco(K_HEART, 0.08f, 0.64f, 28f, 16f, true), Deco(K_HEART, 0.38f, 0.70f, 50f, -14f),
    Deco(K_HEART, 0.86f, 0.74f, 40f, -6f, true), Deco(K_HEART, 0.60f, 0.86f, 66f, 16f), Deco(K_HEART, 0.15f, 0.88f, 56f, -10f),
    Deco(K_HEART, 0.95f, 0.95f, 34f, 10f),
)

private val EightArt = listOf(
    Deco(K_HEART_LINE, 0.14f, 0.07f, 62f, -12f), Deco(K_BALL, 0.70f, 0.05f, 48f), Deco(K_HEART_LINE, 0.92f, 0.18f, 56f, 18f),
    Deco(K_HEART_LINE, 0.38f, 0.22f, 36f, 10f, true), Deco(K_BALL, 0.10f, 0.35f, 40f, -10f), Deco(K_HEART_LINE, 0.62f, 0.38f, 72f, -8f),
    Deco(K_HEART_LINE, 0.90f, 0.55f, 44f, 14f, true), Deco(K_BALL, 0.35f, 0.58f, 46f, 8f), Deco(K_HEART_LINE, 0.10f, 0.72f, 58f, 12f),
    Deco(K_HEART_LINE, 0.70f, 0.78f, 50f, -16f), Deco(K_BALL, 0.90f, 0.88f, 42f, -6f), Deco(K_HEART_LINE, 0.40f, 0.90f, 40f, 8f, true),
)

internal fun heartPath(s: Float): Path = Path().apply {
    moveTo(0f, 0.45f * s)
    cubicTo(-0.55f * s, 0.05f * s, -0.5f * s, -0.45f * s, -0.25f * s, -0.45f * s)
    cubicTo(-0.1f * s, -0.45f * s, 0f, -0.35f * s, 0f, -0.25f * s)
    cubicTo(0f, -0.35f * s, 0.1f * s, -0.45f * s, 0.25f * s, -0.45f * s)
    cubicTo(0.5f * s, -0.45f * s, 0.55f * s, 0.05f * s, 0f, 0.45f * s)
    close()
}

private fun sparkPath(s: Float): Path = Path().apply {
    val r = s / 2f
    val n = s * 0.1f
    moveTo(0f, -r); lineTo(n, -n); lineTo(r, 0f); lineTo(n, n)
    lineTo(0f, r); lineTo(-n, n); lineTo(-r, 0f); lineTo(-n, -n)
    close()
}

private fun DrawScope.leaf(r: Float, color: Color) {
    // a short stem and a leaf on top of a fruit of radius r
    drawLine(Color(0xFF7A5A32).copy(alpha = color.alpha), Offset(0f, -r * 0.92f), Offset(0f, -r * 1.15f), strokeWidth = r * 0.1f, cap = StrokeCap.Round)
    withTransform({ translate(0f, -r * 1.05f); rotate(-28f, Offset.Zero) }) {
        drawOval(color, topLeft = Offset(0f, -r * 0.14f), size = Size(r * 0.8f, r * 0.3f))
    }
}

private fun DrawScope.face(r: Float, a: Float) {
    val ink = Color(0xFF5B3A1E).copy(alpha = a)
    drawCircle(ink, r * 0.065f, Offset(-r * 0.2f, -r * 0.04f))
    drawCircle(ink, r * 0.065f, Offset(r * 0.2f, -r * 0.04f))
    drawCircle(Color(0xFFFF8FA3).copy(alpha = a * 0.7f), r * 0.12f, Offset(-r * 0.36f, r * 0.14f))
    drawCircle(Color(0xFFFF8FA3).copy(alpha = a * 0.7f), r * 0.12f, Offset(r * 0.36f, r * 0.14f))
    drawArc(
        color = ink, startAngle = 20f, sweepAngle = 140f, useCenter = false,
        topLeft = Offset(-r * 0.11f, r * 0.0f), size = Size(r * 0.22f, r * 0.18f),
        style = Stroke(width = r * 0.05f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.slice(r: Float, rim: Color, inner: Color, a: Float) {
    drawCircle(rim.copy(alpha = a), r)
    drawCircle(inner.copy(alpha = a), r * 0.86f)
    for (k in 0 until 8) {
        val ang = k * (PI / 4).toFloat()
        drawLine(
            Color.White.copy(alpha = a * 0.85f),
            Offset(cos(ang) * r * 0.12f, sin(ang) * r * 0.12f),
            Offset(cos(ang) * r * 0.78f, sin(ang) * r * 0.78f),
            strokeWidth = r * 0.07f, cap = StrokeCap.Round,
        )
    }
    drawCircle(Color.White.copy(alpha = a * 0.9f), r * 0.1f)
}

/** Draws one theme's pictures over the whole area. [scale] is 1 for the chat, smaller for the little preview. */
internal fun DrawScope.drawThemeArt(art: String, dark: Boolean, measurer: TextMeasurer?, phase: Float, scale: Float) {
    val list = when (art) {
        "valentine" -> ValentineArt
        "eightball" -> EightArt
        else -> return
    }
    val unit = density * scale
    list.forEachIndexed { i, d ->
        val s = d.size * unit
        val bob = sin(phase + i * 0.9f) * 5f * unit
        val sway = sin(phase + i * 1.7f) * 3f
        withTransform({ translate(d.x * size.width, d.y * size.height + bob); rotate(d.rot + sway, Offset.Zero) }) {
            when (d.kind) {
                K_HEART -> {
                    val c = if (art == "valentine") {
                        if (dark) {
                            Color(0xFFF84973).copy(alpha = if (d.alt) 0.22f else 0.14f)
                        } else if (d.alt) {
                            Color(0xFFF84973).copy(alpha = 0.28f)
                        } else {
                            Color(0xFF611738).copy(alpha = 0.13f)
                        }
                    } else {
                        Color(0xFFFF8FA3).copy(alpha = if (dark) 0.35f else 0.7f)
                    }
                    drawPath(heartPath(s), c)
                }
                K_HEART_LINE -> {
                    val c = if (dark) Color(0xFFCA97E3).copy(alpha = if (d.alt) 0.3f else 0.16f)
                    else if (d.alt) Color(0xFFCA97E3).copy(alpha = 0.5f) else Color(0xFF1A0E5C).copy(alpha = 0.15f)
                    drawPath(heartPath(s), c, style = Stroke(width = s * 0.13f, join = StrokeJoin.Round, cap = StrokeCap.Round))
                }
                K_BALL -> {
                    val body = if (dark) Color(0xFFCA97E3).copy(alpha = 0.22f) else Color(0xFF1A0E5C).copy(alpha = 0.22f)
                    val disc = if (dark) Color(0xFF1A0E5C).copy(alpha = 0.7f) else Color(0xFFCA97E3).copy(alpha = 0.7f)
                    val ink = if (dark) Color(0xFFCA97E3).copy(alpha = 0.9f) else Color(0xFF1A0E5C).copy(alpha = 0.9f)
                    drawCircle(body, s / 2f)
                    drawCircle(disc, s * 0.25f, Offset(-s * 0.04f, -s * 0.1f))
                    if (measurer != null && s > 14f) {
                        val layout = measurer.measure("8", TextStyle(fontSize = (s * 0.3f).toSp(), fontWeight = FontWeight.ExtraBold))
                        drawText(layout, color = ink, topLeft = Offset(-s * 0.04f - layout.size.width / 2f, -s * 0.1f - layout.size.height / 2f))
                    }
                }
                K_ORANGE -> {
                    val a = if (dark) 0.35f else 0.7f
                    val r = s / 2f
                    drawCircle(Color(0xFFF7A12B).copy(alpha = a), r)
                    drawCircle(Color(0xFFFBC46B).copy(alpha = a * 0.6f), r * 0.55f, Offset(-r * 0.25f, -r * 0.3f))
                    leaf(r, Color(0xFF8DB255).copy(alpha = a))
                    face(r, a)
                }
                K_LEMON -> {
                    val a = if (dark) 0.35f else 0.75f
                    drawOval(Color(0xFFF6D743).copy(alpha = a), Offset(-s / 2f, -s * 0.36f), Size(s, s * 0.72f))
                    drawCircle(Color(0xFFF6D743).copy(alpha = a), s * 0.07f, Offset(-s * 0.5f, 0f))
                    drawCircle(Color(0xFFF6D743).copy(alpha = a), s * 0.07f, Offset(s * 0.5f, 0f))
                    withTransform({ translate(s * 0.05f, -s * 0.3f); rotate(-20f, Offset.Zero) }) {
                        drawOval(Color(0xFF8DB255).copy(alpha = a), Offset(0f, -s * 0.06f), Size(s * 0.34f, s * 0.14f))
                    }
                    face(s * 0.42f, a)
                }
                K_ORANGE_SLICE -> slice(s / 2f, Color(0xFFF28C1B), Color(0xFFFFB84D), if (dark) 0.35f else 0.7f)
                K_LEMON_SLICE -> slice(s / 2f, Color(0xFFF2D335), Color(0xFFFFEE8A), if (dark) 0.35f else 0.75f)
                K_LIME_SLICE -> slice(s / 2f, Color(0xFF8DB84A), Color(0xFFD2EA9C), if (dark) 0.35f else 0.7f)
                K_SPARK -> drawPath(sparkPath(s), Color(0xFFFFD84D).copy(alpha = if (dark) 0.5f else 0.9f))
                K_FLOWER -> {
                    val a = if (dark) 0.4f else 0.9f
                    for (k in 0 until 5) {
                        val ang = k * (2 * PI / 5).toFloat()
                        val c = Offset(cos(ang) * s * 0.26f, sin(ang) * s * 0.26f)
                        drawCircle(Color.White.copy(alpha = a), s * 0.2f, c)
                        drawCircle(Color(0xFFE8C9A0).copy(alpha = a * 0.8f), s * 0.2f, c, style = Stroke(width = s * 0.025f))
                    }
                    drawCircle(Color(0xFFF7C948).copy(alpha = a), s * 0.12f)
                }
                K_DOT -> drawCircle(if (d.alt) Color(0xFF8DB84A).copy(alpha = 0.6f) else Color(0xFFF7A12B).copy(alpha = 0.6f), s / 2f)
            }
        }
    }
}

/** Draws a picture so that it covers the whole area (cropped at the sides, never stretched), lined up with the top. */
private fun DrawScope.drawCover(img: ImageBitmap) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return
    val ratio = w / h
    val imgRatio = img.width.toFloat() / img.height.toFloat()
    val srcW: Int
    val srcH: Int
    val srcX: Int
    if (ratio < imgRatio) {
        srcH = img.height
        srcW = (img.height * ratio).roundToInt().coerceIn(1, img.width)
        srcX = (img.width - srcW) / 2
    } else {
        srcW = img.width
        srcH = (img.width / ratio).roundToInt().coerceIn(1, img.height)
        srcX = 0
    }
    drawImage(
        img, srcOffset = IntOffset(srcX, 0), srcSize = IntSize(srcW, srcH),
        dstOffset = IntOffset.Zero, dstSize = IntSize(w.roundToInt(), h.roundToInt()), filterQuality = FilterQuality.Medium,
    )
}

/** Citrus is the picture itself: one version for light mode (cream) and one for dark mode. */
@Composable
private fun Modifier.citrusPicture(): Modifier {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val img = ImageBitmap.imageResource(if (dark) R.drawable.theme_citrus_dark else R.drawable.theme_citrus_light)
    return this.drawBehind { drawCover(img) }
}

/** Puts a theme's drawings behind a chat. No-op for themes without art. */
@Composable
fun Modifier.themeArt(th: ChatTheme): Modifier {
    val art = th.art ?: return this
    if (art == "citrus") return this.citrusPicture()
    val ctx = LocalContext.current
    val reduce = remember { Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val measurer = rememberTextMeasurer()
    // one slow loop (14 s); it is only read while drawing, so the chat itself is not recomposed each frame
    val phase = if (reduce) null else rememberInfiniteTransition(label = "themeArt").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "themeArtPhase",
    )
    return this.drawBehind { drawThemeArt(art, dark, measurer, phase?.value ?: 0f, 1f) }
}

/** The same drawings, small and still, for the theme picker's preview. */
@Composable
fun Modifier.themeArtPreview(th: ChatTheme): Modifier {
    val art = th.art ?: return this
    if (art == "citrus") return this.citrusPicture()
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val measurer = rememberTextMeasurer()
    return this.drawBehind { drawThemeArt(art, dark, measurer, 0f, 0.3f) }
}
