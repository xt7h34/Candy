package com.candy

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The link inside the QR code and the one that is shared: it opens the app on this profile. */
const val SHARE_HOST = "xt7h34.github.io"

fun profileLink(hash: String) = "https://$SHARE_HOST/?u=" + bareHash(hash)

/** True for a profile link from this app: the web link or the older lollipop:// one. */
fun isProfileLink(text: String): Boolean {
    val u = runCatching { Uri.parse(text.trim()) }.getOrNull() ?: return false
    return (u.scheme == "https" && u.host == SHARE_HOST && !u.getQueryParameter("u").isNullOrBlank()) ||
        (u.scheme == "lollipop" && u.host == "u")
}

private val SHARE_GRADIENTS = listOf(
    listOf(Color(0xFFFFD60A), Color(0xFFFF7A18), Color(0xFFFF1F6D)),
    listOf(Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFFA855F7)),
    listOf(Color(0xFF34D399), Color(0xFF06B6D4), Color(0xFF3B82F6)),
    listOf(Color(0xFFF472B6), Color(0xFFC084FC), Color(0xFF6366F1)),
    listOf(Color(0xFF1F2937), Color(0xFF4338CA), Color(0xFF7C3AED)),
)

private fun qrCells(text: String): Array<BooleanArray> {
    val hints = mapOf(
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
        EncodeHintType.MARGIN to 0,
        EncodeHintType.CHARACTER_SET to "UTF-8",
    )
    val m = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, hints)
    return Array(m.height) { y -> BooleanArray(m.width) { x -> m.get(x, y) } }
}

private fun inFinder(x: Int, y: Int, n: Int) = (x < 7 && y < 7) || (x >= n - 7 && y < 7) || (x < 7 && y >= n - 7)
private fun inCenter(x: Int, y: Int, n: Int): Boolean {
    val c = n / 2
    val r = maxOf(2, (n * 0.1f).toInt())
    return x in (c - r)..(c + r) && y in (c - r)..(c + r)
}

/** Dots instead of squares, rounded corner marks, and a clear spot in the middle for the candy. */
private fun DrawScope.drawQr(cells: Array<BooleanArray>, side: Float, brush: Brush) {
    val n = cells.size
    val cell = side / n
    for (y in 0 until n) {
        for (x in 0 until n) {
            if (!cells[y][x] || inFinder(x, y, n) || inCenter(x, y, n)) continue
            drawCircle(brush, cell * 0.44f, Offset((x + 0.5f) * cell, (y + 0.5f) * cell))
        }
    }
    for ((fx, fy) in listOf(0 to 0, n - 7 to 0, 0 to n - 7)) {
        drawRoundRect(brush, Offset(fx * cell + cell / 2f, fy * cell + cell / 2f), Size(6 * cell, 6 * cell), CornerRadius(2f * cell), style = Stroke(cell))
        drawRoundRect(brush, Offset((fx + 2) * cell, (fy + 2) * cell), Size(3 * cell, 3 * cell), CornerRadius(0.9f * cell))
    }
}

/** The same card as a picture to save: gradient, white card, the QR code and the hash. */
private fun renderCard(cells: Array<BooleanArray>, hash: String, colors: List<Color>): Bitmap {
    val w = 1080
    val h = 1440
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = android.graphics.Canvas(bmp)
    val bg = Paint(Paint.ANTI_ALIAS_FLAG)
    bg.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), colors.map { it.toArgb() }.toIntArray(), null, Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)
    val cardL = 100f
    val cardT = 250f
    val cardW = 880f
    val cardH = 960f
    val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    c.drawRoundRect(RectF(cardL, cardT, cardL + cardW, cardT + cardH), 64f, 64f, white)

    val side = 640f
    val qx = cardL + (cardW - side) / 2f
    val qy = cardT + 90f
    val n = cells.size
    val cell = side / n
    val ink = Paint(Paint.ANTI_ALIAS_FLAG)
    ink.shader = LinearGradient(qx, qy, qx + side, qy + side, colors[1].toArgb(), colors[2].toArgb(), Shader.TileMode.CLAMP)
    for (y in 0 until n) {
        for (x in 0 until n) {
            if (!cells[y][x] || inFinder(x, y, n) || inCenter(x, y, n)) continue
            c.drawCircle(qx + (x + 0.5f) * cell, qy + (y + 0.5f) * cell, cell * 0.44f, ink)
        }
    }
    val ring = Paint(ink).apply { style = Paint.Style.STROKE; strokeWidth = cell }
    for ((fx, fy) in listOf(0 to 0, n - 7 to 0, 0 to n - 7)) {
        c.drawRoundRect(RectF(qx + fx * cell + cell / 2f, qy + fy * cell + cell / 2f, qx + (fx + 6.5f) * cell, qy + (fy + 6.5f) * cell), 2f * cell, 2f * cell, ring)
        c.drawRoundRect(RectF(qx + (fx + 2) * cell, qy + (fy + 2) * cell, qx + (fx + 5) * cell, qy + (fy + 5) * cell), 0.9f * cell, 0.9f * cell, ink)
    }
    val emoji = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = side * 0.17f; textAlign = Paint.Align.CENTER }
    c.drawText("🍬", qx + side / 2f, qy + side / 2f + side * 0.06f, emoji)

    val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colors[2].toArgb()
        textSize = 120f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    c.drawText(hash.uppercase(), w / 2f, cardT + cardH - 110f, label)
    return bmp
}

private fun saveToGallery(ctx: Context, bmp: Bitmap, name: String): Boolean {
    return try {
        if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "$name.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Lollipop")
            }
            val uri = ctx.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            ctx.contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            true
        } else {
            val dir = ctx.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: return false
            java.io.File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            true
        }
    } catch (e: Throwable) {
        false
    }
}

/** Your profile as a QR code on a colour you pick, with share, copy link and download. */
@Composable
fun ShareProfileDialog(net: Net, user: CUser, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val link = remember(user.hash) { profileLink(user.hash) }
    val cells = remember(link) { runCatching { qrCells(link) }.getOrNull() }
    var palette by remember { mutableStateOf(0) }
    var scanning by remember { mutableStateOf(false) }
    val colors = SHARE_GRADIENTS[palette % SHARE_GRADIENTS.size]
    val measurer = rememberTextMeasurer()

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colors))) {
            Column(Modifier.fillMaxSize().statusBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Box(Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onDismiss).align(Alignment.CenterStart), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.close), tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Box(
                        Modifier
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.18f))
                            .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                            .clickable { palette++ }
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                    ) { Text(stringResource(R.string.share_colour), color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 2.sp) }
                    Box(Modifier.size(44.dp).clip(CircleShape).clickable { scanning = true }.align(Alignment.CenterEnd), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = stringResource(R.string.scan_title), tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(Modifier.weight(1f))
                Column(
                    Modifier.widthIn(max = 380.dp).fillMaxWidth().padding(horizontal = 28.dp).clip(RoundedCornerShape(28.dp)).background(Color.White).padding(vertical = 28.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (cells != null) {
                        Canvas(Modifier.size(260.dp)) {
                            val side = size.minDimension
                            drawQr(cells, side, Brush.linearGradient(listOf(colors[1], colors[2]), Offset.Zero, Offset(side, side)))
                            val layout = measurer.measure("🍬", TextStyle(fontSize = (side * 0.17f).toSp()))
                            drawText(layout, topLeft = Offset((side - layout.size.width) / 2f, (side - layout.size.height) / 2f))
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(user.hash.uppercase(), color = colors[2], fontSize = 34.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier.widthIn(max = 380.dp).fillMaxWidth().padding(horizontal = 28.dp).clip(RoundedCornerShape(28.dp)).background(Color.White).padding(vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ShareAction(Icons.Rounded.Share, stringResource(R.string.prof_share)) {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, user.name.ifBlank { user.hash } + " " + user.hash + "\n" + link)
                        }
                        ctx.startActivity(Intent.createChooser(send, null))
                    }
                    ShareAction(Icons.Rounded.Link, stringResource(R.string.share_copy)) {
                        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("profile", link))
                        Toast.makeText(ctx, ctx.getString(R.string.share_copied), Toast.LENGTH_SHORT).show()
                    }
                    ShareAction(Icons.Rounded.Download, stringResource(R.string.share_download)) {
                        if (cells != null) {
                            scope.launch {
                                val ok = withContext(Dispatchers.IO) { saveToGallery(ctx, renderCard(cells, user.hash, colors), "lollipop-" + bareHash(user.hash)) }
                                Toast.makeText(ctx, ctx.getString(if (ok) R.string.share_saved else R.string.share_failed), Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1.4f))
            }
        }
    }

    if (scanning) {
        QrScannerDialog(
            onResult = { text ->
                scanning = false
                if (isProfileLink(text)) {
                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(text.trim())).setPackage(ctx.packageName))
                    onDismiss()
                } else {
                    Toast.makeText(ctx, ctx.getString(R.string.scan_not_profile), Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { scanning = false },
        )
    }
}

@Composable
private fun ShareAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(58.dp).clip(CircleShape).border(1.dp, Color(0xFFE5E7EB), CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, contentDescription = null, tint = Color(0xFF111827), modifier = Modifier.size(26.dp)) }
        Spacer(Modifier.height(6.dp))
        Text(label, color = Color(0xFF111827), style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}
