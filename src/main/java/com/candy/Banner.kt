package com.candy

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import android.util.LruCache
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream

/** Banner pictures (the image behind a profile's header), kept in memory by person and version. */
object BannerCache {
    private val mem = LruCache<String, Bitmap>(4)

    private fun prefix(hash: String) = bareHash(hash).lowercase() + ":"

    suspend fun load(token: String, hash: String, version: Long): Bitmap? {
        if (version <= 0L) return null
        val k = prefix(hash) + version
        mem.get(k)?.let { return it }
        val r = CandyApi.fetchBytes("/candy/banner?hash=" + Uri.encode(bareHash(hash)) + "&v=" + version, token, null, 30000)
        val bytes = r.bytes
        if (r.status in 200..299 && bytes != null && bytes.isNotEmpty()) {
            val bmp = withContext(Dispatchers.Default) { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }
            if (bmp != null) {
                mem.put(k, bmp)
                return bmp
            }
        }
        return null
    }

    fun forget(hash: String) {
        val p = prefix(hash)
        for (k in mem.snapshot().keys) if (k.startsWith(p)) mem.remove(k)
    }
}

/** Fills its space with the person's banner (cropped, never stretched). Draws nothing until it has arrived. */
@Composable
fun BannerImage(hash: String, token: String, version: Long, modifier: Modifier = Modifier) {
    var bmp by remember(hash, version) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(hash, version, token) { bmp = BannerCache.load(token, hash, version) }
    val b = bmp
    if (b != null) Image(bitmap = b.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
}

object BannerUploader {
    private const val MAX_W = 1080

    /** Reads the picked image, turns it upright, crops it to 2:1 (wide) and shrinks it to at most 1080 wide. */
    fun prepare(c: Context, uri: Uri): ByteArray? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        c.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            null
        } else {
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= MAX_W) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val raw = c.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            if (raw == null) {
                null
            } else {
                val orientation = c.contentResolver.openInputStream(uri)?.use {
                    ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
                } ?: ExifInterface.ORIENTATION_NORMAL
                val m = Matrix()
                when (orientation) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> m.postRotate(90f)
                    ExifInterface.ORIENTATION_ROTATE_180 -> m.postRotate(180f)
                    ExifInterface.ORIENTATION_ROTATE_270 -> m.postRotate(270f)
                    ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> m.postScale(-1f, 1f)
                    ExifInterface.ORIENTATION_FLIP_VERTICAL -> m.postScale(1f, -1f)
                }
                val upright = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
                var cw = upright.width
                var ch = upright.height
                if (cw.toFloat() / ch > 2f) cw = (ch * 2f).toInt() else ch = (cw / 2f).toInt()
                val cropped = Bitmap.createBitmap(upright, (upright.width - cw) / 2, (upright.height - ch) / 2, cw, ch)
                val done = if (cw > MAX_W) Bitmap.createScaledBitmap(cropped, MAX_W, MAX_W / 2, true) else cropped
                val out = ByteArrayOutputStream()
                done.compress(Bitmap.CompressFormat.JPEG, 82, out)
                out.toByteArray()
            }
        }
    } catch (e: Throwable) {
        null
    }
}

/** Pick a picture for the banner, or remove the one you have. */
@Composable
fun BannerEditorDialog(net: Net, myHash: String, hasBanner: Boolean, onDismiss: () -> Unit, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    fun finish(r: ApiResult) {
        busy = false
        if (r.ok) {
            BannerCache.forget(myHash)
            onChanged()
        } else {
            error = r.message(ctx)
        }
    }

    val pick = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            busy = true
            error = ""
            scope.launch {
                val jpeg = withContext(Dispatchers.IO) { BannerUploader.prepare(ctx, uri) }
                if (jpeg == null) {
                    busy = false
                    error = ctx.getString(R.string.avatar_unreadable)
                } else {
                    finish(net.post("/candy/banner", JSONObject().put("image", Base64.encodeToString(jpeg, Base64.NO_WRAP))))
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(stringResource(R.string.banner_title)) },
        text = {
            Column {
                Text(stringResource(R.string.banner_hint))
                if (error.isNotEmpty()) ErrorText(error)
            }
        },
        confirmButton = { TextButton(onClick = { pick.launch("image/*") }, enabled = !busy) { Text(stringResource(R.string.banner_choose)) } },
        dismissButton = {
            Column {
                if (hasBanner) {
                    TextButton(onClick = { busy = true; scope.launch { finish(net.post("/candy/banner/remove")) } }, enabled = !busy) {
                        Text(stringResource(R.string.banner_remove))
                    }
                }
                TextButton(onClick = onDismiss, enabled = !busy) { Text(stringResource(R.string.cancel)) }
            }
        },
    )
}
