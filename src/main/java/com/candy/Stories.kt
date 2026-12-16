package com.candy

import androidx.compose.animation.core.Animatable
import androidx.compose.material3.Icon
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.graphics.Bitmap
import android.net.Uri
import org.json.JSONArray
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File

private const val STORY_MS = 5000L
private const val STAGE_VIDEO_MAX = 30L * 1024 * 1024

/** The row of circles at the top of the feed. The picture inside each circle is the stage itself. */
@Composable
fun StoriesRow(token: String, groups: List<StoryGroup>, onOpen: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(groups) { g ->
            Column(
                Modifier.width(72.dp).clickable { onOpen(g.ownerHash) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val ring = if (g.allSeen) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.primary
                Box(
                    Modifier
                        .size(68.dp)
                        .border(3.dp, ring, CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape),
                ) {
                    PostImage(g.items.last().id, token, true, 1f)
                }
                Text(
                    if (g.mine) stringResource(R.string.nav_me) else g.ownerName.ifBlank { g.ownerHash },
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Full-screen stage: tap the right side for the next one, the left for the previous one. Photos last 5 seconds; videos play through. */
@Composable
fun StoryViewer(net: Net, hash: String, onBack: () -> Unit, highlightId: String? = null) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var group by remember { mutableStateOf<StoryGroup?>(null) }
    var index by remember { mutableStateOf(0) }
    var bmp by remember { mutableStateOf<Bitmap?>(null) }
    val watched = remember { mutableListOf<String>() }   // story videos opened here, thrown away when you leave
    var error by remember { mutableStateOf("") }
    var viewers by remember { mutableStateOf<List<Member>?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var retry by remember { mutableStateOf(0) }

    LaunchedEffect(hash, retry) {
        if (highlightId != null) {
            // a highlight: saved stages of one person, kept after their 24 hours
            val h = net.get("/candy/highlight?id=" + Uri.encode(highlightId))
            if (h.ok && h.body != null) {
                val o = h.body!!
                val asGroup = JSONObject().put("owner", o.optJSONObject("owner")).put("mine", false).put("allSeen", true).put("items", o.optJSONArray("items"))
                val found = JSONArray().put(asGroup).toStoryGroups().firstOrNull()
                if (found == null || found.items.isEmpty()) onBack() else { group = found; index = 0 }
            } else {
                error = h.message(ctx)
            }
            return@LaunchedEffect
        }
        val r = net.get("/candy/stories")
        if (r.ok) {
            val found = r.body?.optJSONArray("groups").toStoryGroups()
                .firstOrNull { bareHash(it.ownerHash).equals(bareHash(hash), ignoreCase = true) }
            if (found == null) {
                onBack()
            } else {
                group = found
                val firstUnseen = found.items.indexOfFirst { !it.seen }
                index = if (firstUnseen >= 0) firstUnseen else 0
            }
        } else {
            error = r.message(ctx)
        }
    }

    // story videos are kept only while you watch, and removed when you leave
    DisposableEffect(Unit) {
        onDispose {
            ctx.cacheDir.listFiles { f -> f.name.startsWith("stage_") }?.forEach { it.delete() }
            for (id in watched) VideoCache.forget(ctx, "/candy/media?id=" + Uri.encode(id) + "&video=1")
        }
    }

    val g = group
    val item = g?.items?.getOrNull(index)
    val progress = remember(item?.id) { Animatable(0f) }   // how much of this photo's few seconds has gone

    fun next() {
        if (g != null && index < g.items.lastIndex) index++ else onBack()
    }

    // load the picture (or the video), and tell the bot it was seen (not for your own)
    LaunchedEffect(item?.id) {
        val current = item ?: return@LaunchedEffect
        bmp = null
        if (current.kind == "video") {
            // the video itself plays while it downloads (see CandyVideo below); here only the cover picture
            if (current.id !in watched) watched.add(current.id)
            bmp = MediaCache.load(net.token, current.id, true)
        } else {
            bmp = MediaCache.load(net.token, current.id, false)
        }
        if (g != null && !g.mine && highlightId == null) net.post("/candy/story/seen", JSONObject().put("id", current.id))
    }

    // photos move on by themselves after a few seconds, and wait while you hold the picture and carry on from where they stopped
    // (videos move on when they end)
    LaunchedEffect(item?.id, bmp != null, paused) {
        if (item == null || item.kind == "video" || bmp == null || paused) return@LaunchedEffect
        val left = ((1f - progress.value) * STORY_MS).toInt().coerceAtLeast(1)
        progress.animateTo(1f, tween(left, easing = LinearEasing))
        next()
    }

    Box(Modifier.fillMaxSize().background(Color.Black).systemBarsPadding()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val shown = bmp
            if (item != null && item.kind == "video") {
                if (shown != null) {
                    Image(
                        bitmap = shown.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                key(item.id) {
                    CandyVideo(
                        net = net,
                        path = "/candy/media?id=" + Uri.encode(item.id) + "&video=1",
                        playing = !paused,
                        loop = false,
                        onEnded = { next() },
                        onFailed = { error = ctx.getString(R.string.err_generic) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            } else if (shown != null) {
                Image(
                    bitmap = shown.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (error.isEmpty()) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }

            if (item != null) {
                for (o in item.overlays) {
                    OverlayText(o, Modifier.offset(x = maxWidth * o.x, y = maxHeight * o.y))
                }
            }
        }
        if (error.isNotEmpty()) {
            Box(Modifier.align(Alignment.Center).padding(24.dp)) { ErrorText(error) { error = ""; retry++ } }
        }

        if (g != null) {
            // a tap on the left third goes back, anywhere else goes on, and holding the picture pauses it
            Box(
                Modifier.fillMaxSize().pointerInput(g, index) {
                    detectTapGestures(
                        onPress = {
                            paused = true
                            tryAwaitRelease()
                            paused = false
                        },
                        onTap = { pos -> if (pos.x < size.width * 0.35f) { if (index > 0) index-- } else next() },
                    )
                },
            )

            // soft dark edges so the white writing can always be read
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent))),
            )
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)))),
            )

            Column(
                Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in g.items.indices) {
                        Box(
                            Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0x55FFFFFF))
                                .drawBehind {
                                    // read while drawing, so the bar moves without the screen being redrawn
                                    val done = if (i < index) 1f else if (i == index) (if (item?.kind == "video") 1f else progress.value) else 0f
                                    drawRect(Color.White, size = Size(size.width * done, size.height))
                                },
                        )
                    }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Avatar(g.ownerHash, net.token, 36.dp, 0, Modifier.border(1.5.dp, Color.White.copy(alpha = 0.9f), CircleShape))
                    Column(Modifier.weight(1f)) {
                        NameWithBadge(g.ownerName.ifBlank { g.ownerHash }, g.ownerVerified, MaterialTheme.typography.titleSmall, FontWeight.Bold, g.ownerBadge, Color.White)
                        if (item != null) {
                            Text(agoShort(ctx, item.at), color = Color(0xB3FFFFFF), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    AppIconButton(Icons.Rounded.Close, null, onBack, tint = Color.White)
                }
            }

            if (item != null && item.caption.isNotBlank()) {
                Text(
                    item.caption,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 24.dp, vertical = if (g.mine) 80.dp else 32.dp),
                )
            }

            if (g.mine && item != null) {
                Row(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        onClick = {
                            paused = true
                            scope.launch {
                                val r = net.get("/candy/story/viewers?id=" + Uri.encode(item.id))
                                val arr = r.body?.optJSONArray("viewers")
                                val people = ArrayList<Member>()
                                if (r.ok && arr != null) {
                                    for (i in 0 until arr.length()) {
                                        val v = arr.optJSONObject(i) ?: continue
                                        people.add(Member(v.optString("name"), v.optString("hash")))
                                    }
                                }
                                viewers = people
                            }
                        },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Text(item.views.toString(), color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    AppIconButton(Icons.Rounded.Delete, null, { paused = true; confirmDelete = true }, tint = Color.White)
                }
            }
        }
    }

    val shownViewers = viewers
    if (shownViewers != null) {
        AlertDialog(
            onDismissRequest = { viewers = null; paused = false },
            title = { Text(stringResource(R.string.story_viewers_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (shownViewers.isEmpty()) Text(stringResource(R.string.story_no_viewers))
                    for (v in shownViewers) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Avatar(v.hash, net.token, 32.dp)
                            Column {
                                Text(v.name.ifBlank { v.hash })
                                Muted(v.hash)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { viewers = null; paused = false }) { Text(stringResource(R.string.close)) } },
        )
    }

    if (confirmDelete && item != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false; paused = false },
            text = { Text(stringResource(R.string.story_delete_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        scope.launch {
                            val r = net.post("/candy/story/delete", JSONObject().put("id", item.id))
                            if (r.ok) onBack() else { error = r.message(ctx); paused = false }
                        }
                    },
                ) { Text(stringResource(R.string.post_delete)) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false; paused = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
