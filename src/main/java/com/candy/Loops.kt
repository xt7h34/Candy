package com.candy

import androidx.compose.ui.unit.sp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import kotlin.math.abs

private const val LOOP_VIDEO_MAX = 30L * 1024 * 1024

private fun loopFile(c: Context, id: String) = File(c.cacheDir, "loop_$id.mp4")

/**
 * Loops: short videos, one per screen. Swipe up for the next one, tap to pause.
 * With [hash] it plays one person's loops, starting from [startId]. Videos are saved in the cache while you watch.
 */
@Composable
fun LoopsScreen(
    net: Net,
    hash: String?,
    startId: String?,
    refreshKey: Int,
    onBack: (() -> Unit)?,
    onOpenProfile: (String) -> Unit,
    onOpenComments: (String) -> Unit,
) {
    val ctx = LocalContext.current
    var loops by remember { mutableStateOf<List<Post>>(emptyList()) }
    var next by remember { mutableStateOf<Long?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var retry by remember { mutableStateOf(0) }

    suspend fun load(before: Long?) {
        loading = true
        // "@saved" plays the loops you saved, in the order you saved them
        val q = StringBuilder(if (hash == "@saved") "/candy/saved?kind=loop&" else "/candy/loops?")
        if (hash != null && hash != "@saved") q.append("hash=").append(Uri.encode(bareHash(hash))).append('&')
        if (before != null) q.append("before=").append(before)
        val r = net.get(q.toString())
        loading = false
        if (r.ok) {
            val page = r.body?.optJSONArray("items").toPosts()
            loops = if (before == null) page else loops + page
            next = if (r.body?.isNull("next") == false) r.body?.optLong("next") else null
            error = ""
        } else {
            error = r.message(ctx)
        }
    }

    LaunchedEffect(hash, refreshKey, retry) { load(null) }

    // light mode: the bars around a square loop are light too (dark mode keeps the black). A loop that fills the screen keeps white writing.
    val lightMode = MaterialTheme.colorScheme.background.luminance() > 0.5f
    var pageCovers by remember { mutableStateOf(false) }
    val overVideo = !lightMode || pageCovers
    val fg = if (overVideo) Color.White else MaterialTheme.colorScheme.onSurface
    // how far the pager has moved away from the first loop (0 = on it, 1 = one loop down): drives the title's fade-out
    var scrollAway by remember { mutableStateOf(0f) }
    val liftPx = with(LocalDensity.current) { 18.dp.toPx() }

    Box(Modifier.fillMaxSize().background(if (lightMode) MaterialTheme.colorScheme.background else Color.Black)) {
        if (loops.isEmpty()) {
            Column(
                Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (loading) {
                    CircularProgressIndicator()
                } else {
                    if (error.isEmpty()) {
                        Text(stringResource(R.string.loops_empty), color = fg)
                    } else {
                        ErrorText(error) { retry++ }
                    }
                }
            }
        } else {
            val start = remember { loops.indexOfFirst { it.id == startId }.coerceAtLeast(0) }
            val pager = rememberPagerState(initialPage = start) { loops.size }

            LaunchedEffect(pager) {
                snapshotFlow { pager.currentPage + pager.currentPageOffsetFraction }.collect { scrollAway = it }
            }

            // fetch more near the end, and get the beginning of the next two videos ready so they start the moment you swipe
            LaunchedEffect(pager.currentPage, loops.size) {
                val more = next
                if (more != null && !loading && pager.currentPage >= loops.size - 2) load(more)
                for (i in 1..2) {
                    loops.getOrNull(pager.currentPage + i)?.let {
                        VideoCache.preload(ctx, net.token, "/candy/media?id=" + Uri.encode(it.id) + "&video=1")
                    }
                }
            }

            VerticalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                LoopPage(
                    net = net,
                    loop = loops[page],
                    active = pager.currentPage == page,
                    near = abs(pager.currentPage - page) <= 1,
                    onOpenProfile = onOpenProfile,
                    onOpenComments = onOpenComments,
                    onCovers = { pageCovers = it },
                )
            }
        }

        if (onBack != null) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .systemBarsPadding()
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(if (overVideo) Color.Black.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
            ) {
                AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack, tint = fg)
            }
        } else if (loops.isNotEmpty()) {
            // the screen is already below the status bar, so no extra inset here (it used to be added twice).
            // The word fades and floats up a little as you swipe to the next loop, and comes back when you return.
            Text(
                stringResource(R.string.nav_loops),
                color = fg,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(horizontal = Space.lg, vertical = Space.sm)
                    .graphicsLayer {
                        val p = scrollAway.coerceIn(0f, 1f)
                        alpha = 1f - p
                        translationY = -liftPx * p
                        val k = 1f - 0.12f * p
                        scaleX = k; scaleY = k
                    },
            )
        }
    }
}

@Composable
private fun LoopPage(
    net: Net,
    loop: Post,
    active: Boolean,
    near: Boolean,
    onOpenProfile: (String) -> Unit,
    onOpenComments: (String) -> Unit,
    onCovers: (Boolean) -> Unit,
) {
    val ctx = LocalContext.current
    var poster by remember(loop.id) { mutableStateOf<Bitmap?>(null) }
    var failed by remember(loop.id) { mutableStateOf(false) }
    var firstFrame by remember(loop.id) { mutableStateOf(false) }
    var playing by remember(loop.id) { mutableStateOf(true) }
    var sending by remember(loop.id) { mutableStateOf(false) }
    var burst by remember(loop.id) { mutableStateOf(0) }
    var expanded by remember(loop.id) { mutableStateOf(false) }
    val like = rememberLikeState(net, loop.id, loop.liked, loop.likes)
    val videoPath = "/candy/media?id=" + Uri.encode(loop.id) + "&video=1"

    LaunchedEffect(loop.id) { poster = MediaCache.load(net.token, loop.id, false) }

    // a page next to the one on screen (if it is built) gets its video's beginning ready
    LaunchedEffect(loop.id, near, active) {
        if (near && !active) VideoCache.preload(ctx, net.token, videoPath)
    }

    // count a view when it comes on screen
    LaunchedEffect(loop.id, active) {
        if (active) net.post("/candy/loop/view", JSONObject().put("id", loop.id))
    }

    val lightMode = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val cover0 = poster
    // true once we know the video fills the whole screen (then the writing sits on the picture, so it stays white)
    val covers = cover0 != null && cover0.width.toFloat() / cover0.height.toFloat() < 0.8f
    val overVideo = !lightMode || covers
    val fg = if (overVideo) Color.White else MaterialTheme.colorScheme.onSurface
    LaunchedEffect(active, covers) { if (active) onCovers(covers) }

    Box(Modifier.fillMaxSize().background(if (lightMode) MaterialTheme.colorScheme.background else Color.Black)) {
        val cover = poster
        // like Reels: a video made for a phone (tall) fills the whole screen; a wide one stays whole in the middle
        val fill = cover == null || cover.width.toFloat() / cover.height.toFloat() < 0.8f
        if (cover != null) {
            Image(
                bitmap = cover.asImageBitmap(),
                contentDescription = null,
                contentScale = if (fill) ContentScale.Crop else ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (active && !failed) {
            // plays while it downloads; the cover picture stays under it until the first frame
            CandyVideo(
                net = net,
                path = videoPath,
                playing = playing,
                loop = true,
                onFailed = { failed = true },
                onFirstFrame = { firstFrame = true },
                fill = fill,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (cover == null && !firstFrame && !failed) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }

        // one tap pauses or plays, two taps like
        Box(
            Modifier.fillMaxSize().pointerInput(loop.id) {
                detectTapGestures(
                    onTap = { playing = !playing },
                    onDoubleTap = { like.like(); burst++ },
                )
            },
        )

        // the writing and the buttons stay on the edges of the screen, whatever shape the video is, like Reels
        if (overVideo) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)))),
            )
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent))),
            )
        }

        HeartBurst(burst, Modifier.align(Alignment.Center))
        AnimatedVisibility(
            visible = !playing,
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn() + scaleIn(initialScale = 0.7f),
            exit = fadeOut() + scaleOut(targetScale = 1.2f),
        ) {
            Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.45f)) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.padding(18.dp).size(44.dp))
            }
        }

        LoopInfo(
            net, loop, expanded, { expanded = !expanded }, onOpenProfile, fg,
            Modifier.align(Alignment.BottomStart).fillMaxWidth(0.74f).padding(start = Space.lg, end = Space.sm, bottom = Space.lg),
        )
        Column(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(end = Space.sm, bottom = Space.lg)
                // light mode on a square loop: the buttons straddle the picture and the light bar, so they get a soft light backing
                .then(
                    if (overVideo) Modifier
                    else Modifier.clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)).padding(vertical = Space.sm, horizontal = 6.dp),
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Space.sm),
        ) {
            LoopActions(net, loop, like, true, fg, onOpenComments) { sending = true }
            Text(stringResource(R.string.loop_views, loop.views), color = fg.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
        }

        if (sending) SendLoopDialog(net, loop.id) { sending = false }
    }
}

/** Send a loop to someone in a message. People you have a Flow with are on top: it counts for today. */
@Composable
private fun SendLoopDialog(net: Net, loopId: String, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var flows by remember { mutableStateOf<List<FlowInfo>>(emptyList()) }
    var groupTargets by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }   // name to id, groups that allow loops
    var typed by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val r = net.get("/candy/flows")
        if (r.ok) flows = r.body?.optJSONArray("flows").toFlows().filter { it.status == "active" }
    }
    LaunchedEffect(Unit) {
        val r = net.get("/candy/dm/inbox")
        val arr = r.body?.optJSONArray("groups")
        if (r.ok && arr != null) {
            val list = ArrayList<Pair<String, String>>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                if (o.optBoolean("allowLoops", true)) list.add(o.optString("name") to o.optString("id"))
            }
            groupTargets = list
        }
    }

    // into a group: a plain message with the loop (a Flow does not count there)
    fun sendToGroup(id: String) {
        scope.launch {
            busy = true
            error = ""
            val r = net.post("/candy/group/send", JSONObject().put("gid", id).put("loop", loopId))
            busy = false
            if (r.ok) done = ctx.getString(R.string.loop_sent) else error = r.message(ctx)
        }
    }

    fun sendTo(hash: String) {
        scope.launch {
            busy = true
            error = ""
            val r = net.post("/candy/dm/send", JSONObject().put("hash", bareHash(hash)).put("loop", loopId))
            busy = false
            if (r.ok) {
                val streak = r.body?.optJSONObject("flow")?.optInt("streak") ?: 0
                done = ctx.getString(R.string.loop_sent) + if (streak > 0) "  ${ChatPrefs.flowEmoji(ctx)} $streak" else ""
            } else {
                error = r.message(ctx)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.loop_send_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (f in flows) {
                    TextButton(onClick = { sendTo(f.peerHash) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                        Text(ChatPrefs.flowEmoji(ctx) + " " + f.streak + "  " + f.peerName.ifBlank { f.peerHash })
                    }
                }
                for ((gName, gid) in groupTargets) {
                    TextButton(onClick = { sendToGroup(gid) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                        Text("👥 " + gName.ifBlank { gid })
                    }
                }
                Field(stringResource(R.string.loop_send_hash), typed, { typed = it })
                if (done.isNotEmpty()) Text(done, color = MaterialTheme.colorScheme.primary)
                ErrorText(error)
            }
        },
        confirmButton = {
            TextButton(onClick = { sendTo(typed) }, enabled = !busy && typed.isNotBlank()) { Text(stringResource(R.string.post_send)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
}

/** Someone's loops as a grid of squares with a play mark. */
@Composable
fun LoopsSection(net: Net, hash: String, refreshKey: Int, onOpen: (String) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var loops by remember { mutableStateOf<List<Post>>(emptyList()) }
    var next by remember { mutableStateOf<Long?>(null) }
    var loading by remember { mutableStateOf(true) }

    suspend fun load(before: Long?) {
        loading = true
        val q = "/candy/loops?hash=" + Uri.encode(bareHash(hash)) + (if (before != null) "&before=$before" else "")
        val r = net.get(q)
        loading = false
        if (r.ok) {
            val page = r.body?.optJSONArray("items").toPosts()
            loops = if (before == null) page else loops + page
            next = if (r.body?.isNull("next") == false) r.body?.optLong("next") else null
        }
    }

    LaunchedEffect(hash, refreshKey) {
        loops = emptyList()
        load(null)
    }

    if (loops.isEmpty() && !loading) return

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(stringResource(R.string.prof_loops))
        for (row in loops.chunked(3)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (l in row) {
                    Box(Modifier.weight(1f).clickable { onOpen(l.id) }) {
                        PostImage(l.id, net.token, true, 1f)
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.align(Alignment.BottomStart).padding(4.dp).size(24.dp))
                    }
                }
                for (i in row.size until 3) Spacer(Modifier.weight(1f))
            }
        }
        if (loading) Spinner()
        val more = next
        if (more != null && !loading) {
            TextButton(onClick = { scope.launch { load(more) } }) { Text(stringResource(R.string.load_more)) }
        }
    }
}

/** Who posted the loop and what they wrote; tap the writing to read all of it. */
@Composable
private fun LoopInfo(
    net: Net,
    loop: Post,
    expanded: Boolean,
    onToggle: () -> Unit,
    onOpenProfile: (String) -> Unit,
    fg: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Space.sm)) {
        Row(
            Modifier.clip(CircleShape).clickable { onOpenProfile(loop.ownerHash) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.sm),
        ) {
            Avatar(loop.ownerHash, net.token, 38.dp, 0, Modifier.border(1.5.dp, fg.copy(alpha = 0.9f), CircleShape))
            Box(Modifier.weight(1f, fill = false)) {
                NameWithBadge(loop.ownerName.ifBlank { loop.ownerHash }, loop.ownerVerified, MaterialTheme.typography.titleSmall, FontWeight.Bold, loop.ownerBadge, fg)
            }
        }
        if (loop.caption.isNotBlank()) {
            Text(
                loop.caption,
                color = fg,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (expanded) 12 else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggle,
                ),
            )
        }
    }
}

/** Like, comments, send and save, white on the video: tall (a column at the side) or flat (a row under the writing). */
@Composable
private fun LoopActions(
    net: Net,
    loop: Post,
    like: LikeState,
    vertical: Boolean,
    fg: Color,
    onOpenComments: (String) -> Unit,
    onShare: () -> Unit,
) {
    LikeButton(net, loop.id, loop.liked, loop.likes, idleTint = fg, vertical = vertical, state = like)
    ActionPill(
        androidx.compose.material.icons.Icons.Outlined.ChatBubbleOutline,
        stringResource(R.string.comment_desc),
        { onOpenComments(loop.id) },
        label = loop.comments.toString(),
        tint = fg,
        vertical = vertical,
    )
    ActionPill(
        androidx.compose.material.icons.Icons.AutoMirrored.Rounded.Send,
        stringResource(R.string.share_desc),
        onShare,
        tint = fg,
        vertical = vertical,
    )
    SaveButton(net, loop.id, loop.saved, fg, vertical = vertical)
}
