package com.candy

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ─────────────────────────── Drifts: shapes, colours, the strip, the viewer and the composer ───────────────────────────

const val DRIFT_CHARS = 210

/** The shapes a drift can take. "thought" is the default, the same bubble as on the profile. */
val DRIFT_SHAPES = listOf("thought", "speech", "blob", "pixel", "card", "cat", "clip", "star", "tail", "drip", "orbit")
private val AVATAR_SHAPES = setOf("card", "cat", "clip", "star", "tail", "drip", "orbit")

/** These shapes hold the person's photo inside them; the others are a bubble above the photo. */
fun driftHasAvatar(shape: String) = shape in AVATAR_SHAPES

/** The same drift as a plain bubble above the photo (used where the photo sits apart, like the profile). */
fun DriftStyle.asBubble(): DriftStyle = if (driftHasAvatar(shape)) DriftStyle("thought", color, emoji, sticker) else this

private val DRIFT_SWATCHES = listOf(
    0xF59AD1, 0xE5484D, 0xF5A524, 0xF7D84A, 0x8DB84A, 0x30A46C, 0x12A594,
    0x3E9BF0, 0x5B6CFF, 0x9E7BE6, 0xCA97E3, 0xFFFFFF, 0x8B8D98, 0x2B2538,
)

private val DRIFT_EMOJIS = listOf(
    "😀", "😂", "🥹", "😍", "😎", "🤔", "😴", "😭", "😡", "🥳", "🤩", "😇",
    "🔥", "✨", "💯", "🎉", "💔", "❤️", "💜", "🩷", "🌙", "☀️", "🌈", "🌸",
    "🍋", "🍊", "🍓", "☕", "🎧", "🎮", "📚", "✈️", "🐱", "🐶", "🦋", "🌹",
)

@Composable
private fun driftFill(style: DriftStyle, shape: String): Color {
    style.color?.let { return Color(0xFF000000.toInt() or it) }
    return when (shape) {
        "speech", "drip" -> Color(0xFFF59AD1)
        "blob" -> Color(0xFF5E6384)
        "pixel" -> Color(0xFFD9C8FF)
        "card" -> Color(0xFF3A3354)
        "cat" -> Color(0xFF2A2433)
        "clip" -> Color(0xFF9E7BE6)
        "star" -> Color(0xFF8C74C9)
        "tail", "orbit" -> Color(0xFF2B2538)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
}

private fun driftInk(fill: Color): Color = if (fill.luminance() > 0.5f) Color(0xFF1B1226) else Color.White
private fun driftAccent(fill: Color): Color = if (fill.luminance() > 0.5f) lerp(fill, Color.Black, 0.35f) else lerp(fill, Color.White, 0.5f)

private fun starPath(cx: Float, cy: Float, outer: Float, inner: Float): Path = Path().apply {
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outer else inner
        val a = -PI / 2 + i * PI / 5
        val x = cx + (cos(a) * r).toFloat()
        val y = cy + (sin(a) * r).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun sparkPath(cx: Float, cy: Float, r: Float): Path = Path().apply {
    val n = r * 0.2f
    moveTo(cx, cy - r); lineTo(cx + n, cy - n); lineTo(cx + r, cy); lineTo(cx + n, cy + n)
    lineTo(cx, cy + r); lineTo(cx - n, cy + n); lineTo(cx - r, cy); lineTo(cx - n, cy - n)
    close()
}

private fun DrawScope.pixelBox(color: Color, x: Float, y: Float, w: Float, h: Float, p: Float) {
    drawRect(color, Offset(x + p, y), Size(w - 2 * p, h))
    drawRect(color, Offset(x, y + p), Size(w, h - 2 * p))
}

/** Space around the content so it sits inside each shape (and away from its tail, ears, crown...). */
private fun shapePad(shape: String, tail: Boolean = true, tailUp: Boolean = false): PaddingValues = when (shape) {
    "thought" -> PaddingValues(start = 16.dp, end = 16.dp, top = if (tail && tailUp) 25.dp else 11.dp, bottom = if (tail && !tailUp) 25.dp else 11.dp)
    "speech" -> PaddingValues(start = 16.dp, end = 16.dp, top = 11.dp, bottom = if (tail) 21.dp else 11.dp)
    "blob" -> PaddingValues(start = 18.dp, end = 18.dp, top = 19.dp, bottom = if (tail) 21.dp else 12.dp)
    "pixel" -> PaddingValues(start = 16.dp, end = 16.dp, top = 11.dp, bottom = if (tail) 21.dp else 11.dp)
    "card" -> PaddingValues(start = 10.dp, end = 24.dp, top = 10.dp, bottom = 10.dp)
    "cat" -> PaddingValues(start = 12.dp, end = 20.dp, top = 20.dp, bottom = 10.dp)
    "clip" -> PaddingValues(start = 12.dp, end = 34.dp, top = 18.dp, bottom = 10.dp)
    "tail" -> PaddingValues(start = 12.dp, end = 24.dp, top = 12.dp, bottom = if (tail) 22.dp else 12.dp)
    "drip" -> PaddingValues(start = 12.dp, end = 20.dp, top = 24.dp, bottom = 24.dp)
    "orbit" -> PaddingValues(start = 12.dp, end = 26.dp, top = 8.dp, bottom = 8.dp)
    else -> PaddingValues(0.dp)
}

/** [tail] false = no little circles / pointer: for a drift that sits right on top of another one. */
private fun DrawScope.drawDriftShape(shape: String, fill: Color, accent: Color, tail: Boolean = true, tailUp: Boolean = false) {
    val u = density
    val w = size.width
    val h = size.height
    when (shape) {
        "speech" -> {
            val bh = if (tail) h - 10 * u else h
            drawRoundRect(fill, Offset.Zero, Size(w, bh), CornerRadius(20 * u))
            if (tail) {
                val pointer = Path().apply { moveTo(w - 40 * u, bh - 1 * u); lineTo(w - 22 * u, h); lineTo(w - 16 * u, bh - 1 * u); close() }
                drawPath(pointer, fill)
            }
            drawPath(sparkPath(10 * u, 6 * u, 6 * u), accent)
        }
        "blob" -> {
            val top = 8 * u
            val bh = if (tail) h - 10 * u else h
            drawRoundRect(fill, Offset(0f, top), Size(w, bh - top), CornerRadius(22 * u))
            drawCircle(fill, 12 * u, Offset(w * 0.22f, top + 4 * u))
            drawCircle(fill, 10 * u, Offset(w * 0.72f, top + 3 * u))
            if (tail) drawCircle(fill, 7 * u, Offset(w - 18 * u, bh))
            drawRoundRect(Color.White.copy(alpha = 0.2f), Offset(14 * u, top + 6 * u), Size(w * 0.3f, 4 * u), CornerRadius(2 * u))
        }
        "pixel" -> {
            val t = if (tail) 10 * u else 0f
            val bh = h - t
            pixelBox(accent, 0f, 0f, w, bh, 4 * u)
            pixelBox(fill, 2 * u, 2 * u, w - 4 * u, bh - 4 * u, 3 * u)
            if (tail) {
                drawRect(accent, Offset(w - 32 * u, bh - 2 * u), Size(14 * u, 8 * u))
                drawRect(fill, Offset(w - 30 * u, bh - 2 * u), Size(10 * u, 4 * u))
                drawRect(accent, Offset(w - 32 * u, bh + 5 * u), Size(6 * u, 4 * u))
            }
        }
        "card" -> {
            drawRoundRect(fill.copy(alpha = 0.92f), Offset.Zero, size, CornerRadius(18 * u))
            drawRoundRect(accent.copy(alpha = 0.7f), Offset.Zero, size, CornerRadius(18 * u), style = Stroke(1.5f * u))
            drawPath(sparkPath(w - 13 * u, 12 * u, 7 * u), accent)
            drawCircle(accent, 2.5f * u, Offset(w - 10 * u, h - 10 * u))
        }
        "cat" -> {
            val top = 12 * u
            val ears = Path().apply {
                moveTo(12 * u, top + 8 * u); lineTo(20 * u, 0f); lineTo(36 * u, top + 2 * u); close()
                moveTo(w - 12 * u, top + 8 * u); lineTo(w - 20 * u, 0f); lineTo(w - 36 * u, top + 2 * u); close()
            }
            drawPath(ears, fill)
            drawPath(ears, accent, style = Stroke(1.5f * u, join = StrokeJoin.Round))
            drawRoundRect(fill, Offset(0f, top), Size(w, h - top), CornerRadius(26 * u))
            drawRoundRect(accent, Offset(0f, top), Size(w, h - top), CornerRadius(26 * u), style = Stroke(1.5f * u))
        }
        "clip" -> {
            val top = 8 * u
            drawRoundRect(fill, Offset(0f, top), Size(w, h - top), CornerRadius(14 * u))
            drawRoundRect(Color.White.copy(alpha = 0.16f), Offset(0f, top), Size(w, (h - top) * 0.45f), CornerRadius(14 * u))
            rotate(14f, Offset(w - 24 * u, 16 * u)) {
                drawRoundRect(accent, Offset(w - 30 * u, 0f), Size(12 * u, 32 * u), CornerRadius(6 * u), style = Stroke(2.5f * u, cap = StrokeCap.Round))
                drawLine(accent, Offset(w - 24 * u, 8 * u), Offset(w - 24 * u, 24 * u), strokeWidth = 2.5f * u, cap = StrokeCap.Round)
            }
        }
        "star" -> {
            val r = minOf(w, h) / 2f
            val p = starPath(w / 2f, h / 2f + r * 0.04f, r * 0.84f, r * 0.55f)
            drawPath(p, fill.copy(alpha = 0.95f))
            drawPath(p, fill.copy(alpha = 0.95f), style = Stroke(r * 0.2f, join = StrokeJoin.Round))
            drawPath(p, accent.copy(alpha = 0.75f), style = Stroke(1.5f * u, join = StrokeJoin.Round))
            drawPath(sparkPath(10 * u, 12 * u, 6 * u), accent)
            drawCircle(Color(0xFFF84973), 11 * u, Offset(w - 16 * u, h - 16 * u))
            drawPath(heartPath(11 * u).let { hp -> Path().apply { addPath(hp, Offset(w - 16 * u, h - 16 * u)) } }, Color.White)
        }
        "tail" -> {
            val bh = if (tail) h - 10 * u else h
            drawRoundRect(fill.copy(alpha = 0.94f), Offset.Zero, Size(w, bh), CornerRadius(26 * u))
            drawRoundRect(accent.copy(alpha = 0.8f), Offset.Zero, Size(w, bh), CornerRadius(26 * u), style = Stroke(1.5f * u))
            if (tail) {
                val pointer = Path().apply { moveTo(22 * u, bh - 1 * u); lineTo(22 * u, h); lineTo(40 * u, bh - 1 * u); close() }
                drawPath(pointer, fill.copy(alpha = 0.94f))
                drawPath(pointer, accent.copy(alpha = 0.8f), style = Stroke(1.5f * u, join = StrokeJoin.Round))
            }
            drawCircle(Color(0xFF1B1226), 10 * u, Offset(w - 12 * u, 8 * u))
            drawPath(Path().apply { addPath(heartPath(10 * u), Offset(w - 12 * u, 8 * u)) }, Color(0xFFF84973))
        }
        "drip" -> {
            val top = 12 * u
            val bh = h - 12 * u
            drawRoundRect(fill, Offset(0f, top), Size(w, bh - top), CornerRadius(24 * u))
            for (fx in listOf(0.3f, 0.64f)) {
                drawRect(fill, Offset(w * fx - 5 * u, bh - 6 * u), Size(10 * u, 9 * u))
                drawCircle(fill, 5 * u, Offset(w * fx, bh + 4 * u))
            }
            drawCircle(fill, 3 * u, Offset(w * 0.86f, bh + 5 * u))
            val crown = Path().apply {
                moveTo(10 * u, top - 1 * u); lineTo(10 * u, top - 9 * u); lineTo(16 * u, top - 4 * u); lineTo(22 * u, top - 11 * u)
                lineTo(28 * u, top - 4 * u); lineTo(34 * u, top - 9 * u); lineTo(34 * u, top - 1 * u); close()
            }
            drawPath(crown, accent, style = Stroke(1.5f * u, join = StrokeJoin.Round))
        }
        "orbit" -> {
            drawRoundRect(fill.copy(alpha = 0.94f), Offset.Zero, size, CornerRadius(h / 2f))
            drawRoundRect(accent.copy(alpha = 0.7f), Offset.Zero, size, CornerRadius(h / 2f), style = Stroke(1.5f * u))
            rotate(-6f, Offset(w / 2f, h / 2f)) {
                drawOval(accent.copy(alpha = 0.55f), Offset(-4 * u, h * 0.12f), Size(w + 8 * u, h * 0.76f), style = Stroke(1.5f * u))
            }
            drawCircle(accent, 6 * u, Offset(w - 15 * u, 11 * u))
            drawCircle(fill, 5 * u, Offset(w - 12 * u, 9 * u))
            drawPath(sparkPath(14 * u, h - 8 * u, 5 * u), accent)
        }
        else -> {   // "thought": the profile's bubble, with its two little circles
            if (tail && tailUp) {
                // the little circles on top, pointing up at the photo in the chat's header
                drawRoundRect(fill, Offset(0f, 14 * u), Size(w, h - 14 * u), CornerRadius(18 * u))
                drawCircle(fill, 5.5f * u, Offset(w * 0.12f, 12 * u))
                drawCircle(fill, 2.8f * u, Offset(w * 0.12f - 4 * u, 3.5f * u))
            } else {
                val bh = if (tail) h - 14 * u else h
                drawRoundRect(fill, Offset.Zero, Size(w, bh), CornerRadius(18 * u))
                if (tail) {
                    drawCircle(fill, 5.5f * u, Offset(w * 0.2f, bh + 2 * u))
                    drawCircle(fill, 2.8f * u, Offset(w * 0.2f + 4 * u, bh + 10.5f * u))
                }
            }
        }
    }
}

/**
 * One drift drawn in its shape and colour. The person's photo goes into the shapes that hold it ([avatar] gets the size to use);
 * [editor] replaces the text when the drift is being written.
 */
@Composable
fun DriftFace(
    style: DriftStyle,
    text: String,
    token: String,
    modifier: Modifier = Modifier,
    large: Boolean = false,
    avatar: @Composable (Dp) -> Unit = {},
    editor: (@Composable (Color, TextStyle) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    tail: Boolean = true,
    tailUp: Boolean = false,
) {
    val shape = if (style.shape in DRIFT_SHAPES) style.shape else "thought"
    val hasAvatar = driftHasAvatar(shape)
    val fill = driftFill(style, shape)
    val ink = driftInk(fill)
    val accent = driftAccent(fill)
    val base = if (large) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium
    val textStyle = base.copy(color = ink, textAlign = if (hasAvatar) TextAlign.Start else TextAlign.Center)
    val avSize = if (large) 56.dp else 40.dp
    val click = if (onClick != null) {
        Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
    } else {
        Modifier
    }

    Box(modifier.padding(top = if (style.emoji.isNotEmpty()) 9.dp else 0.dp, start = if (style.emoji.isNotEmpty()) 7.dp else 0.dp)) {
        if (shape == "star") {
            val s = if (large) 190.dp else 118.dp
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(s).then(click).drawBehind { drawDriftShape(shape, fill, accent) }, contentAlignment = Alignment.Center) {
                    avatar(s * 0.5f)
                }
                if (editor != null) {
                    Spacer(Modifier.height(8.dp))
                    editor(MaterialTheme.colorScheme.onSurface, base.copy(color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center))
                } else if (large && text.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(text, style = base, textAlign = TextAlign.Center)
                }
            }
        } else {
            Box(
                Modifier
                    .then(click)
                    .widthIn(min = if (hasAvatar) 132.dp else 76.dp)
                    .drawBehind { drawDriftShape(shape, fill, accent, tail, tailUp) }
                    .padding(shapePad(shape, tail, tailUp)),
            ) {
                val body: @Composable () -> Unit = {
                    Column(
                        horizontalAlignment = if (hasAvatar) Alignment.Start else Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (style.sticker.isNotEmpty()) StickerImage(style.sticker, token, if (large) 96.dp else 52.dp)
                        if (editor != null) {
                            editor(ink, textStyle)
                        } else if (text.isNotBlank()) {
                            Text(text, style = textStyle, maxLines = if (large) 10 else 3, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                if (hasAvatar) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        avatar(avSize)
                        Spacer(Modifier.width(10.dp))
                        Box(Modifier.weight(1f, fill = false)) { body() }
                    }
                } else {
                    body()
                }
            }
        }
        if (style.emoji.isNotEmpty()) {
            Text(style.emoji, fontSize = 20.sp, modifier = Modifier.align(Alignment.TopStart).offset(x = (-7).dp, y = (-9).dp))
        }
    }
}

// ─────────────────────────── The strip at the top of the chats ───────────────────────────

/** My drifts first (or an empty one to start writing), then everyone else's, newest first. */
@Composable
fun DriftsStrip(
    net: Net,
    myHash: String,
    mine: List<Drift>,
    others: List<Drift>,
    slots: Int,
    onCompose: () -> Unit,
    onEditMine: (Drift) -> Unit,
    onOpenOther: (Drift) -> Unit,
    onOpenChat: (String) -> Unit,
) {
    val people = others
        .filter { it.ownerHash.isNotEmpty() && it.ownerHash != myHash }
        .groupBy { it.ownerHash }
        .values
        .sortedByDescending { list -> list.maxOf { it.postedAt } }
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Bottom,
        contentPadding = PaddingValues(vertical = 6.dp),
    ) {
        item(key = "me") {
            DriftPerson(
                net = net, hash = myHash, name = stringResource(R.string.drift_you),
                drifts = mine.sortedBy { it.postedAt }, isMe = true, canAdd = mine.size < maxOf(1, slots),
                onDrift = { onEditMine(it) }, onAvatar = { if (mine.isEmpty()) onCompose() }, onAdd = onCompose,
            )
        }
        items(people, key = { it.first().ownerHash }) { list ->
            val first = list.first()
            DriftPerson(
                net = net, hash = first.ownerHash, name = first.ownerName.ifBlank { first.ownerHash },
                drifts = list.sortedBy { it.postedAt }, isMe = false, canAdd = false,
                onDrift = { onOpenOther(it) }, onAvatar = { onOpenChat(first.ownerHash) }, onAdd = {},
            )
        }
    }
}

/**
 * Drifts one above the other (Plus: two). The upper ones are plain tight bubbles stuck to the next one, and only the lowest
 * has the little circles pointing at the photo, so the stack reads as one thing instead of a bubble floating away.
 */
@Composable
fun DriftStack(
    drifts: List<Drift>,
    token: String,
    maxWidth: Dp,
    modifier: Modifier = Modifier,
    bubbleOnly: Boolean = false,
    tailUp: Boolean = false,
    avatar: @Composable (Dp) -> Unit = {},
    onClick: (Drift) -> Unit,
) {
    val none: @Composable (Dp) -> Unit = { }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        drifts.forEachIndexed { i, d ->
            // the one that carries the little circles: the lowest normally, the first when they point up (private chat)
            val pointer = if (tailUp) i == 0 else i == drifts.lastIndex
            val st = if (bubbleOnly) d.style.asBubble() else d.style
            DriftFace(
                style = st, text = d.shownText, token = token,
                modifier = Modifier.widthIn(max = maxWidth).padding(bottom = if (i == drifts.lastIndex) 0.dp else 3.dp),
                avatar = if (pointer || st.shape == "star") avatar else none,
                onClick = { onClick(d) },
                tail = pointer,
                tailUp = tailUp,
            )
        }
    }
}

@Composable
private fun DriftPerson(
    net: Net,
    hash: String,
    name: String,
    drifts: List<Drift>,
    isMe: Boolean,
    canAdd: Boolean,
    onDrift: (Drift) -> Unit,
    onAvatar: () -> Unit,
    onAdd: () -> Unit,
) {
    val token = net.token
    val last = drifts.lastOrNull()
    val avatarInFace = last != null && driftHasAvatar(last.style.shape)
    Column(Modifier.widthIn(min = 84.dp, max = 200.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (drifts.isEmpty() && isMe) {
            DriftFace(DriftStyle(), stringResource(R.string.drift_placeholder_me), token, Modifier.widthIn(max = 150.dp), onClick = onAdd)
        }
        // two drifts (Plus) sit one right on top of the other
        if (drifts.isNotEmpty()) {
            DriftStack(
                drifts = drifts, token = token, maxWidth = 190.dp,
                avatar = { s -> Avatar(hash, token, s, modifier = Modifier.clip(CircleShape)) },
                onClick = onDrift,
            )
            Spacer(Modifier.height(2.dp))
        }
        if (!avatarInFace) {
            Box {
                Avatar(hash, token, 56.dp, modifier = Modifier.clip(CircleShape).clickable(onClick = onAvatar))
                if (isMe && (drifts.isEmpty() || canAdd)) PlusBadge(Modifier.align(Alignment.BottomEnd), onAdd)
            }
        } else if (isMe && canAdd) {
            PlusBadge(Modifier, onAdd)
        }
        Text(
            name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 3.dp),
        )
    }
}

@Composable
private fun PlusBadge(modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.size(22.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp)) }
}

// ─────────────────────────── Opening someone's drift: look, reply, react ───────────────────────────

private fun driftQuoteJson(d: Drift): JSONObject {
    val o = JSONObject().put("text", d.shownText).put("shape", d.style.shape).put("emoji", d.style.emoji)
    d.style.color?.let { o.put("color", it) }
    if (d.style.sticker.isNotEmpty()) o.put("sticker", d.style.sticker)
    return o
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriftViewerSheet(net: Net, d: Drift, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var reply by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val name = d.ownerName.ifBlank { d.ownerHash }
    val mins = ((System.currentTimeMillis() - d.postedAt) / 60_000L).coerceAtLeast(0L)
    val ago = if (mins < 60) ctx.getString(R.string.drift_ago_m, mins.toInt()) else ctx.getString(R.string.drift_ago_h, (mins / 60).toInt())

    fun sendReply(text: String) {
        if (busy || text.isBlank()) return
        scope.launch {
            busy = true
            error = ""
            val body = JSONObject().put("hash", bareHash(d.ownerHash)).put("text", text.trim()).put("drift", driftQuoteJson(d))
            val r = net.post("/candy/dm/send", body)
            busy = false
            if (r.ok) {
                Toast.makeText(ctx, ctx.getString(R.string.drift_sent), Toast.LENGTH_SHORT).show()
                onDismiss()
            } else {
                error = r.message(ctx)
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 16.dp).imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("$name · $ago", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))
            DriftFace(
                style = d.style, text = d.shownText, token = net.token, large = true, modifier = Modifier.widthIn(max = 320.dp),
                avatar = { s -> Avatar(d.ownerHash, net.token, s, modifier = Modifier.clip(CircleShape)) },
            )
            if (!driftHasAvatar(d.style.shape)) {
                Spacer(Modifier.height(4.dp))
                Avatar(d.ownerHash, net.token, 84.dp, modifier = Modifier.clip(CircleShape))
            }
            Spacer(Modifier.height(24.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = reply, onValueChange = { reply = it.take(500) },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    modifier = Modifier.weight(1f).padding(vertical = 10.dp),
                    decorationBox = { inner ->
                        Box {
                            if (reply.isEmpty()) Text(stringResource(R.string.drift_reply_to, name), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
                            inner()
                        }
                    },
                )
                if (reply.isNotBlank()) {
                    TextButton(onClick = { sendReply(reply) }, enabled = !busy) { Text(stringResource(R.string.drift_send)) }
                } else {
                    for (e in listOf("😘", "😮", "😂", "🔥")) {
                        Text(e, fontSize = 24.sp, modifier = Modifier.clip(CircleShape).clickable(enabled = !busy) { sendReply(e) }.padding(6.dp))
                    }
                    Text("❤️", fontSize = 26.sp, modifier = Modifier.clip(CircleShape).clickable(enabled = !busy) { sendReply("❤️") }.padding(6.dp))
                }
            }
            if (error.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                ErrorText(error)
            }
        }
    }
}

// ─────────────────────────── Writing a drift ───────────────────────────

@Composable
fun DriftComposer(net: Net, onDismiss: () -> Unit, onPosted: () -> Unit) = DriftComposerScreen(net, null, onDismiss, onPosted)

@Composable
fun DriftEditor(net: Net, drift: Drift, onDismiss: () -> Unit, onSaved: () -> Unit) = DriftComposerScreen(net, drift, onDismiss, onSaved)

/** A small outlined pill with a coloured icon (or the chosen emoji), like the tools of a note composer. */
@Composable
private fun ToolPill(icon: ImageVector, tint: Color, active: Boolean, onClick: () -> Unit, emoji: String = "") {
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier
            .size(width = 50.dp, height = 38.dp)
            .clip(shape)
            .background(if (active) tint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(if (active) 1.5.dp else 1.dp, if (active) tint else MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (emoji.isNotEmpty()) Text(emoji, fontSize = 18.sp) else Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

private val TOOL_PINK = Color(0xFFFF4D8D)
private val TOOL_PURPLE = Color(0xFF8E6BFF)
private val TOOL_GREEN = Color(0xFF22C55E)
private val TOOL_AMBER = Color(0xFFFFB020)

@Composable
private fun DriftComposerScreen(net: Net, initial: Drift?, onDismiss: () -> Unit, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val token = net.token
    var text by remember { mutableStateOf(initial?.shownText.orEmpty()) }
    var shape by remember { mutableStateOf(initial?.style?.shape ?: "thought") }
    var color by remember { mutableStateOf(initial?.style?.color) }
    var emoji by remember { mutableStateOf(initial?.style?.emoji.orEmpty()) }
    var sticker by remember { mutableStateOf(initial?.style?.sticker.orEmpty()) }
    var panel by remember { mutableStateOf("") }              // "", "color" or "shape"
    var pickEmoji by remember { mutableStateOf(false) }
    var pickSticker by remember { mutableStateOf(false) }
    var pickAudience by remember { mutableStateOf(false) }
    var bubbles by remember { mutableStateOf<List<Bubble>>(emptyList()) }
    var audience by remember { mutableStateOf("") }           // empty = all my followers, otherwise a bubble name
    var myHash by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var hue by remember { mutableStateOf(300f) }
    var confirmDelete by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        val me = net.get("/candy/me")
        if (me.ok) myHash = me.body?.optString("hash").orEmpty()
        val r = net.get("/candy/bubbles")
        if (r.ok) bubbles = r.body?.optJSONArray("bubbles").toBubbles()
    }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    val style = DriftStyle(shape, color, emoji, sticker)
    val canShare = !busy && (text.isNotBlank() || sticker.isNotEmpty())

    fun share() {
        scope.launch {
            busy = true
            error = ""
            val st = JSONObject().put("shape", shape).put("emoji", emoji)
            if (color != null) st.put("color", color) else st.put("color", JSONObject.NULL)
            if (sticker.isNotEmpty()) st.put("sticker", sticker)
            val r = if (initial != null) {
                net.post("/candy/drift/edit", JSONObject().put("postedAt", initial.postedAt).put("text", text.trim()).put("style", st))
            } else {
                val body = JSONObject().put("text", text.trim()).put("style", st)
                if (audience.isNotEmpty()) body.put("audience", audience)
                net.post("/candy/drift", body)
            }
            busy = false
            if (r.ok) onDone() else error = r.message(ctx)
        }
    }

    fun deleteIt() {
        val target = initial ?: return
        scope.launch {
            busy = true
            error = ""
            val r = net.post("/candy/drift/delete", JSONObject().put("postedAt", target.postedAt))
            busy = false
            if (r.ok) onDone() else error = r.message(ctx)
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            // everything is one column from the top (nothing is pinned to the bottom), so it never hides behind the keyboard or the system bar
            Column(
                Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.fillMaxWidth()) {
                    Box(
                        Modifier.padding(12.dp).size(44.dp).clip(CircleShape).clickable(onClick = onDismiss).align(Alignment.CenterStart),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.close), modifier = Modifier.size(26.dp)) }
                }
                Spacer(Modifier.height(8.dp))
                DriftFace(
                    style = style, text = text, token = token, large = true, modifier = Modifier.widthIn(max = 320.dp),
                    avatar = { s -> if (myHash.isNotEmpty()) Avatar(myHash, token, s, modifier = Modifier.clip(CircleShape)) else Box(Modifier.size(s).clip(CircleShape).background(Color.Gray.copy(alpha = 0.4f))) },
                    editor = { ink, tstyle ->
                        BasicTextField(
                            value = text, onValueChange = { text = it.take(DRIFT_CHARS) },
                            textStyle = tstyle, cursorBrush = SolidColor(ink),
                            modifier = Modifier.widthIn(min = 90.dp, max = 260.dp).focusRequester(focus),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.Center) {
                                    if (text.isEmpty()) Text(stringResource(R.string.drift_write_hint), style = tstyle.copy(color = ink.copy(alpha = 0.55f)))
                                    inner()
                                }
                            },
                        )
                    },
                )
                if (!driftHasAvatar(shape)) {
                    Spacer(Modifier.height(4.dp))
                    Box {
                        if (myHash.isNotEmpty()) Avatar(myHash, token, 80.dp, modifier = Modifier.clip(CircleShape)) else Box(Modifier.size(80.dp).clip(CircleShape).background(Color.Gray.copy(alpha = 0.4f)))
                        Box(
                            Modifier.align(Alignment.BottomEnd).size(28.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .clickable { panel = if (panel == "color") "" else "color" },
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Rounded.Palette, contentDescription = null, tint = TOOL_PINK, modifier = Modifier.size(16.dp)) }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToolPill(Icons.Rounded.Palette, TOOL_PINK, panel == "color", { panel = if (panel == "color") "" else "color" })
                    ToolPill(Icons.Rounded.Category, TOOL_PURPLE, panel == "shape", { panel = if (panel == "shape") "" else "shape" })
                    ToolPill(Icons.Rounded.EmojiEmotions, TOOL_GREEN, sticker.isNotEmpty(), { if (sticker.isNotEmpty()) sticker = "" else pickSticker = true })
                    ToolPill(Icons.Rounded.Mood, TOOL_AMBER, emoji.isNotEmpty(), { if (emoji.isNotEmpty()) emoji = "" else pickEmoji = true }, emoji)
                }
                AnimatedVisibility(panel == "color") {
                    Column(Modifier.padding(top = 14.dp, start = 20.dp, end = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(30.dp).clip(CircleShape).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape).clickable { color = null },
                                contentAlignment = Alignment.Center,
                            ) { Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            for (c in DRIFT_SWATCHES) {
                                Box(
                                    Modifier.size(30.dp).clip(CircleShape).background(Color(0xFF000000.toInt() or c))
                                        .border(if (color == c) 3.dp else 1.dp, if (color == c) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                        .clickable { color = c },
                                )
                            }
                        }
                        Slider(
                            value = hue, onValueChange = { hue = it; color = Color.hsv(it, 0.5f, 0.95f).toArgb() and 0xFFFFFF },
                            valueRange = 0f..360f, modifier = Modifier.widthIn(max = 320.dp),
                        )
                    }
                }
                AnimatedVisibility(panel == "shape") {
                    Row(Modifier.padding(top = 14.dp).horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (sh in DRIFT_SHAPES) {
                            Box(
                                Modifier
                                    .size(104.dp, 78.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                    .border(if (shape == sh) 2.dp else 1.dp, if (shape == sh) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                    .clickable { shape = sh },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(Modifier.wrapContentSize(unbounded = true).graphicsLayer(scaleX = 0.5f, scaleY = 0.5f)) {
                                    DriftFace(
                                        DriftStyle(sh, color), "Aa", token,
                                        avatar = { s -> Box(Modifier.size(s).clip(CircleShape).background(Color.Gray.copy(alpha = 0.5f))) },
                                    )
                                }
                            }
                        }
                    }
                }
                if (error.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    ErrorText(error)
                }
                Spacer(Modifier.height(20.dp))
                // who sees it, and the share button: right under the tools, not at the bottom of the screen
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (initial == null) {
                        Text(
                            if (audience.isEmpty()) stringResource(R.string.prof_audience_all) else stringResource(R.string.prof_audience_bubble, audience),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { pickAudience = true }.padding(8.dp),
                        )
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    Button(onClick = { share() }, enabled = canShare) { Text(stringResource(R.string.drift_share)) }
                }
                if (initial != null) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { confirmDelete = true }, enabled = !busy) {
                        Text(stringResource(R.string.drift_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.drift_delete)) },
            text = { Text(stringResource(R.string.drift_delete_confirm)) },
            confirmButton = { TextButton(onClick = { confirmDelete = false; deleteIt() }) { Text(stringResource(R.string.drift_delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (pickSticker) {
        StickerPicker(net, onPick = { sticker = it; pickSticker = false }, onDismiss = { pickSticker = false })
    }
    if (pickEmoji) {
        AlertDialog(
            onDismissRequest = { pickEmoji = false },
            title = { Text(stringResource(R.string.drift_emoji_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    for (row in DRIFT_EMOJIS.chunked(6)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            for (e in row) Text(e, fontSize = 28.sp, modifier = Modifier.clip(CircleShape).clickable { emoji = e; pickEmoji = false }.padding(6.dp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { pickEmoji = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (pickAudience) {
        AlertDialog(
            onDismissRequest = { pickAudience = false },
            title = { Text(stringResource(R.string.prof_audience)) },
            text = {
                Column {
                    Row(Modifier.fillMaxWidth().clickable { audience = ""; pickAudience = false }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = audience.isEmpty(), onClick = { audience = ""; pickAudience = false })
                        Text(stringResource(R.string.prof_audience_all))
                    }
                    for (b in bubbles) {
                        Row(Modifier.fillMaxWidth().clickable { audience = b.name; pickAudience = false }, verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = audience == b.name, onClick = { audience = b.name; pickAudience = false })
                            Text(stringResource(R.string.prof_audience_bubble, b.name))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { pickAudience = false }) { Text(stringResource(R.string.close)) } },
        )
    }
}
