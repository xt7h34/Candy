package com.candy

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.text.format.DateUtils
import android.util.Base64
import android.util.LruCache
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.text.DateFormat
import java.util.Date
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** "5 min", "2 hours", "3 days": a duration as plain text (no composition needed). */
internal fun durationLabel(ctx: Context, ms: Long): String = when {
    ms % 86_400_000L == 0L -> ctx.getString(R.string.dur_days, (ms / 86_400_000L).toInt())
    ms % 3_600_000L == 0L -> ctx.getString(R.string.dur_hours, (ms / 3_600_000L).toInt())
    else -> ctx.getString(R.string.dur_minutes, (ms / 60_000L).toInt())
}

/** The line in the middle of a group chat ("A added B"), also used for the preview in the chats list. */
internal fun groupSysText(ctx: Context, sys: String, value: String, mine: Boolean, actor: String, target: String): String {
    val a = if (mine) ctx.getString(R.string.group_you) else actor.ifBlank { "?" }
    val t = target.ifBlank { "?" }
    return when (sys) {
        "create" -> ctx.getString(R.string.group_sys_create, a, value)
        "add" -> ctx.getString(R.string.group_sys_add, a, t)
        "remove" -> ctx.getString(if (value == "ban") R.string.group_sys_ban else R.string.group_sys_remove, a, t)
        "pin" -> ctx.getString(R.string.group_sys_pin, a)
        "leave" -> ctx.getString(R.string.group_sys_leave, a)
        "rename" -> ctx.getString(R.string.group_sys_rename, a, value)
        "role" -> when (value) {
            "admin" -> ctx.getString(R.string.group_sys_role_admin, a, t)
            "owner" -> ctx.getString(R.string.group_sys_role_owner, t)
            else -> ctx.getString(R.string.group_sys_role_member, a, t)
        }
        "manage" -> ctx.getString(if (value == "all") R.string.group_sys_manage_all else R.string.group_sys_manage_admins, a)
        "perm" -> ctx.getString(R.string.group_sys_perm, a)
        "desc" -> ctx.getString(R.string.group_sys_desc, a)
        "photo" -> ctx.getString(if (value == "removed") R.string.group_sys_photo_removed else R.string.group_sys_photo, a)
        "join" -> ctx.getString(R.string.group_sys_join, a)
        "cleared" -> ctx.getString(R.string.group_sys_cleared)
        "timeout" -> ctx.getString(
            R.string.group_sys_timeout, a, t,
            DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(value.toLongOrNull() ?: 0L)),
        )
        "untimeout" -> ctx.getString(R.string.group_sys_untimeout, a, t)
        "transfer" -> ctx.getString(R.string.group_sys_transfer, a, t)
        "disappear" -> {
            val ms = value.toLongOrNull() ?: 0L
            if (ms <= 0L) ctx.getString(R.string.group_sys_disappear_off, a) else ctx.getString(R.string.group_sys_disappear_on, a, durationLabel(ctx, ms))
        }
        "unpin" -> ctx.getString(R.string.group_sys_unpin, a)
        "unban" -> ctx.getString(R.string.group_sys_unban, a, t)
        "rank" -> if (value.isBlank()) ctx.getString(R.string.group_sys_rank_off, a, t) else ctx.getString(R.string.group_sys_rank, a, t, value)
        "allow" -> {
            val parts = value.split(":")
            val kindLabel = ctx.getString(if (parts.getOrElse(0) { "" } == "posts") R.string.group_kind_posts else R.string.group_kind_loops)
            ctx.getString(if (parts.getOrElse(1) { "" } == "on") R.string.group_sys_allow_on else R.string.group_sys_allow_off, a, kindLabel)
        }
        "invite_reset" -> ctx.getString(R.string.group_sys_invite_reset, a)
        "invite_toggle" -> ctx.getString(if (value == "on") R.string.group_sys_invite_on else R.string.group_sys_invite_off, a)
        "approval" -> ctx.getString(if (value == "on") R.string.group_sys_approval_on else R.string.group_sys_approval_off, a)
        else -> ""
    }
}

private object GroupPhotoCache {
    val cache = LruCache<String, Bitmap>(60)
}

/** The round picture of a group: its photo when it has one, otherwise the people icon. */
@Composable
fun GroupAvatar(size: Dp, modifier: Modifier = Modifier, gid: String = "", version: Int = 0, token: String = "") {
    var photo by remember(gid, version) { mutableStateOf<Bitmap?>(null) }
    val big = size > 64.dp
    if (gid.isNotEmpty() && version > 0) {
        val key = gid + ":" + version + ":" + (if (big) "f" else "t")
        LaunchedEffect(key) {
            val hit = GroupPhotoCache.cache.get(key)
            if (hit != null) {
                photo = hit
            } else {
                val r = CandyApi.fetchBytes("/candy/group/avatar?gid=" + Uri.encode(gid) + "&v=" + version + (if (big) "" else "&thumb=1"), token)
                val bytes = r.bytes
                if (r.status in 200..299 && bytes != null && bytes.isNotEmpty()) {
                    val decoded = withContext(Dispatchers.Default) { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }
                    if (decoded != null) {
                        GroupPhotoCache.cache.put(key, decoded)
                        photo = decoded
                    }
                }
            }
        }
    }
    val shown = photo
    if (shown != null) {
        Image(
            bitmap = shown.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop,
            modifier = modifier.size(size).clip(CircleShape),
        )
    } else {
        Box(
            modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Group, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(size * 0.5f))
        }
    }
}

// ───────────────────────── one message of a group ─────────────────────────

private class GMsg(
    val n: Int,
    val mine: Boolean,
    val at: Long,
    val text: String,
    val deleted: Boolean,
    val sys: String?,
    val sysValue: String,
    val actorName: String,
    val targetName: String,
    val senderName: String,
    val senderHash: String,
    val replyN: Int,
    val replyText: String,
    val replyKind: String,
    val replyWho: String,
    val replyMine: Boolean,
    val myReaction: String?,
    val reactions: List<Pair<String, Int>>,
    val voiceMs: Long?,
    val hasImage: Boolean,
    val imageW: Int,
    val imageH: Int,
    val mentionNames: List<String>,
    val mentionAll: Boolean,
    val mentionsMe: Boolean,
    val edited: Boolean,
    val forwarded: Boolean,
    val poll: GPoll?,
    val stickerId: String?,
    val loopId: String?,
    val loopOwnerHash: String,
    val loopOwnerName: String,
    val loopGone: Boolean,
    val trackId: String?,
    val trackOwnerHash: String,
    val trackOwnerName: String,
    val trackCaption: String,
    val trackHasImage: Boolean,
    val trackGone: Boolean,
    val blockedHidden: Boolean,
    val rankName: String,
    val rankColor: Int?,
)

private class GPoll(
    val q: String,
    val options: List<Pair<String, Int>>,
    val mine: List<Int>,
    val multi: Boolean,
    val closed: Boolean,
    val voters: Int,
)

private fun JSONObject.toGPoll(): GPoll {
    val opts = ArrayList<Pair<String, Int>>()
    val arr = optJSONArray("options")
    if (arr != null) {
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            opts.add(o.optString("t") to o.optInt("c"))
        }
    }
    val mine = ArrayList<Int>()
    val m = optJSONArray("mine")
    if (m != null) for (i in 0 until m.length()) mine.add(m.optInt(i))
    return GPoll(optString("q"), opts, mine, optBoolean("multi"), optBoolean("closed"), optInt("voters"))
}

private fun JSONObject.toGMsg(): GMsg? {
    val n = optInt("n", 0)
    if (n <= 0) return null
    val sender = optJSONObject("sender")
    val actor = optJSONObject("actor")
    val target = optJSONObject("target")
    val reply = optJSONObject("reply")
    val reactionObj = optJSONObject("reactions")
    val mineReaction = if (reactionObj == null || reactionObj.isNull("mine")) null else reactionObj.optString("mine").ifEmpty { null }
    val counts = ArrayList<Pair<String, Int>>()
    val rc = optJSONArray("reactionCounts")
    if (rc != null) {
        for (i in 0 until rc.length()) {
            val o = rc.optJSONObject(i) ?: continue
            counts.add(o.optString("e") to o.optInt("c"))
        }
    }
    val voice = optJSONObject("voice")
    val image = optJSONObject("image")
    val rank = sender?.optJSONObject("rank")
    val loopObj = optJSONObject("loop")
    val trackObj = optJSONObject("track")
    val mentionList = ArrayList<String>()
    val ment = optJSONArray("mentions")
    if (ment != null) {
        for (i in 0 until ment.length()) ment.optJSONObject(i)?.optString("name")?.takeIf { it.isNotBlank() }?.let { mentionList.add(it) }
    }
    return GMsg(
        n = n,
        mine = optBoolean("mine"),
        at = optLong("at"),
        text = optString("text"),
        deleted = optBoolean("deleted"),
        sys = optString("sys").ifEmpty { null },
        sysValue = optString("value"),
        actorName = actor?.optString("name").orEmpty(),
        targetName = target?.optString("name").orEmpty(),
        senderName = sender?.optString("name").orEmpty(),
        senderHash = sender?.optString("hash").orEmpty(),
        replyN = reply?.optInt("n", 0) ?: 0,
        replyText = reply?.optString("text").orEmpty(),
        replyKind = reply?.optString("kind").orEmpty(),
        replyWho = reply?.optString("senderName").orEmpty(),
        replyMine = reply?.optBoolean("mine") == true,
        myReaction = mineReaction,
        reactions = counts,
        voiceMs = if (voice != null) voice.optLong("ms") else null,
        hasImage = image != null,
        imageW = image?.optInt("w") ?: 0,
        imageH = image?.optInt("h") ?: 0,
        mentionNames = mentionList,
        mentionAll = optBoolean("mentionAll"),
        mentionsMe = optBoolean("mentionsMe"),
        edited = !isNull("edited") && optLong("edited") > 0L,
        forwarded = optBoolean("forwarded"),
        poll = optJSONObject("poll")?.toGPoll(),
        stickerId = optJSONObject("sticker")?.optString("id")?.takeIf { it.isNotEmpty() },
        loopId = loopObj?.optString("id")?.takeIf { it.isNotEmpty() },
        loopOwnerHash = loopObj?.optJSONObject("owner")?.optString("hash").orEmpty(),
        loopOwnerName = loopObj?.optJSONObject("owner")?.optString("name").orEmpty(),
        loopGone = loopObj?.optBoolean("gone") == true,
        trackId = trackObj?.optString("id")?.takeIf { it.isNotEmpty() },
        trackOwnerHash = trackObj?.optJSONObject("owner")?.optString("hash").orEmpty(),
        trackOwnerName = trackObj?.optJSONObject("owner")?.optString("name").orEmpty(),
        trackCaption = trackObj?.optString("caption").orEmpty(),
        trackHasImage = trackObj?.optBoolean("hasImage") == true,
        trackGone = trackObj?.optBoolean("gone") == true,
        blockedHidden = optBoolean("blockedHidden"),
        rankName = rank?.optString("name").orEmpty(),
        rankColor = if (rank == null || rank.isNull("color")) null else rank.optInt("color"),
    )
}

/** The text of a message with the @mentions in bold. */
private fun mentionText(text: String, names: List<String>, all: Boolean, color: Color): AnnotatedString {
    val tokens = names.map { "@" + it } + (if (all) listOf("@all") else emptyList())
    val marks = ArrayList<Pair<Int, Int>>()
    for (t in tokens) {
        var from = 0
        while (true) {
            val i = text.indexOf(t, from, ignoreCase = true)
            if (i < 0) break
            marks.add(i to i + t.length)
            from = i + t.length
        }
    }
    if (marks.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        for ((a, b) in marks) addStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold), a, b)
    }
}

/** A short line standing for a message (its text, or what kind of message it is). */
private fun gSnippet(ctx: Context, m: GMsg): String = when {
    m.stickerId != null -> "😊 " + ctx.getString(R.string.chat_kind_sticker)
    m.loopId != null -> "🎬 " + ctx.getString(R.string.chat_kind_loop)
    m.trackId != null -> "🖼️ " + ctx.getString(R.string.chat_kind_track)
    m.poll != null -> "📊 " + m.poll.q
    m.voiceMs != null -> "🎤 " + ctx.getString(R.string.chat_kind_voice)
    m.hasImage && m.text.isEmpty() -> "📷 " + ctx.getString(R.string.chat_kind_image)
    else -> m.text
}

// ───────────────────────── picking people ─────────────────────────

/** People I follow (and a search box for anyone else), each with a tick. [picked] is filled as people are tapped. */
@Composable
private fun PeoplePicker(net: Net, exclude: Set<String>, picked: MutableList<CUser>, modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }
    var following by remember { mutableStateOf<List<CUser>>(emptyList()) }
    var found by remember { mutableStateOf<List<CUser>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val r = net.get("/candy/following")
        if (r.ok) following = r.body?.optJSONArray("users").toUsers()
        loading = false
    }
    LaunchedEffect(query) {
        found = emptyList()
        val q = query.trim()
        if (q.length < 2) return@LaunchedEffect
        delay(350)
        val r = net.get("/candy/search?q=" + Uri.encode(q))
        if (r.ok) found = r.body?.optJSONArray("results").toUsers()
    }

    val q = query.trim().removePrefix("#").lowercase()
    val people = (
        if (q.isEmpty()) following
        else following.filter { it.name.lowercase().contains(q) || it.hash.lowercase().contains(q) } + found
        )
        .distinctBy { it.hash }
        .filter { !it.isMe && bareHash(it.hash) !in exclude }

    Column(modifier) {
        Field(
            stringResource(R.string.new_search), query, { query = it.take(60) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        )
        LazyColumn(contentPadding = PaddingValues(bottom = LocalBarInset.current + 16.dp), modifier = Modifier.fillMaxSize()) {
            items(people, key = { it.hash }) { u ->
                val on = picked.any { it.hash == u.hash }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { if (on) picked.removeAll { it.hash == u.hash } else picked.add(u) }
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Avatar(u.hash, net.token, 48.dp)
                    Column(Modifier.weight(1f)) {
                        NameWithBadge(u.name.ifBlank { u.hash }, u.verified, MaterialTheme.typography.titleMedium, FontWeight.Bold, u.badge)
                        Text(
                            "#" + u.hash.removePrefix("#"), style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        if (on) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, contentDescription = null,
                        tint = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (people.isEmpty() && !loading) {
                item {
                    Text(
                        stringResource(R.string.new_none), color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                    )
                }
            }
        }
    }
}

// ───────────────────────── a new group ─────────────────────────

@Composable
fun NewGroupScreen(net: Net, onBack: () -> Unit, onCreated: (String) -> Unit) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    val picked = remember { mutableStateListOf<CUser>() }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    fun create() {
        if (busy || name.isBlank() || picked.isEmpty()) return
        scope.launch {
            busy = true
            error = ""
            val hashes = JSONArray()
            for (u in picked) hashes.put(bareHash(u.hash))
            val r = net.post("/candy/group/create", JSONObject().put("name", name.trim()).put("members", hashes))
            busy = false
            val gid = r.body?.optJSONObject("group")?.optString("id").orEmpty()
            if (r.ok && gid.isNotEmpty()) onCreated(gid) else error = r.message(ctx)
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
            Text(
                stringResource(R.string.group_new_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(start = 12.dp),
            )
            TextButton(onClick = { create() }, enabled = !busy && name.isNotBlank() && picked.isNotEmpty()) {
                Text(stringResource(R.string.group_create))
            }
        }
        Field(
            stringResource(R.string.group_name_hint), name, { name = it.take(40) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        )
        Column(Modifier.padding(horizontal = 16.dp)) {
            ErrorText(error)
            Muted(stringResource(R.string.group_selected, picked.size))
        }
        PeoplePicker(net, emptySet(), picked, Modifier.weight(1f))
    }
}

/** Add people to a group that already exists (from its info screen). */
@Composable
private fun AddMembersScreen(net: Net, gid: String, exclude: Set<String>, onBack: () -> Unit, onDone: () -> Unit) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val picked = remember { mutableStateListOf<CUser>() }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    fun add() {
        if (busy || picked.isEmpty()) return
        scope.launch {
            busy = true
            error = ""
            val hashes = JSONArray()
            for (u in picked) hashes.put(bareHash(u.hash))
            val r = net.post("/candy/group/add", JSONObject().put("gid", gid).put("hashes", hashes))
            busy = false
            if (r.ok) onDone() else error = r.message(ctx)
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
            Text(
                stringResource(R.string.group_add_members), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(start = 12.dp),
            )
            TextButton(onClick = { add() }, enabled = !busy && picked.isNotEmpty()) { Text(stringResource(R.string.group_add)) }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            ErrorText(error)
            Muted(stringResource(R.string.group_selected, picked.size))
        }
        PeoplePicker(net, exclude, picked, Modifier.weight(1f))
    }
}

// ───────────────────────── the chat of a group ─────────────────────────

/**
 * A group conversation: messages from everyone with their names and pictures, replies, reactions,
 * photos and voice messages. New messages arrive like in a private chat (a tap from the bot, or a short poll).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GroupChatScreen(
    net: Net,
    gid: String,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenInfo: () -> Unit,
    onOpenLoop: (String, String) -> Unit,
    onOpenPost: (String) -> Unit,
) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val listState = rememberLazyListState()
    val key = "group:" + gid

    val messages = remember { mutableStateListOf<GMsg>() }
    var title by remember { mutableStateOf("") }
    var count by remember { mutableStateOf(0) }
    var myRole by remember { mutableStateOf("member") }
    var avatarV by remember { mutableStateOf(0) }
    var canPost by remember { mutableStateOf(true) }
    var canPin by remember { mutableStateOf(false) }
    var isStaff by remember { mutableStateOf(false) }
    var pins by remember { mutableStateOf<List<GMsg>>(emptyList()) }
    var pinsOpen by remember { mutableStateOf(false) }
    var themeId by remember { mutableStateOf("default") }                 // my own theme for this group
    var timeoutUntil by remember { mutableStateOf(0L) }                   // I am muted until (0 = no)
    var editing by remember { mutableStateOf<GMsg?>(null) }
    var forwarding by remember { mutableStateOf<GMsg?>(null) }
    var seenFor by remember { mutableStateOf<GMsg?>(null) }
    var pollDialog by remember { mutableStateOf(false) }
    var showStickers by remember { mutableStateOf(false) }
    var typingHash by remember { mutableStateOf("") }               // who is writing now (for the bubble)
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<GHit>>(emptyList()) }
    var candidates by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }   // name to hash, for @mentions
    val mentionPicks = remember { mutableStateListOf<Pair<String, String>>() }
    var mentionAllPicked by remember { mutableStateOf(false) }
    var latest by remember { mutableStateOf(0) }
    var rev by remember { mutableStateOf(0) }
    var typingNames by remember { mutableStateOf<List<String>>(emptyList()) }
    var gone by remember { mutableStateOf(false) }
    var hasOlder by remember { mutableStateOf(false) }
    var scrolledOnce by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var replyTo by remember { mutableStateOf<GMsg?>(null) }
    var selected by remember { mutableStateOf<GMsg?>(null) }
    var morePicker by remember { mutableStateOf<GMsg?>(null) }
    var deleting by remember { mutableStateOf<GMsg?>(null) }
    var imageMsg by remember { mutableStateOf<GMsg?>(null) }
    var pendingImage by remember { mutableStateOf<Uri?>(null) }
    var pendingPreview by remember { mutableStateOf<Bitmap?>(null) }

    val recorder = remember { VoiceRecorder(ctx) }
    var recording by remember { mutableStateOf(false) }
    var recPaused by remember { mutableStateOf(false) }
    var limitReached by remember { mutableStateOf(false) }
    var recElapsed by remember { mutableStateOf(0L) }
    val amps = remember { mutableStateListOf<Float>() }

    fun apply(body: JSONObject?) {
        val g = body?.optJSONObject("group")
        if (g != null) {
            title = g.optString("name")
            count = g.optInt("count")
            myRole = g.optString("myRole", "member")
            avatarV = g.optInt("avatarV")
            canPost = g.optBoolean("canPost", true)
            canPin = g.optBoolean("canPin")
            isStaff = g.optBoolean("isStaff")
            themeId = g.optString("theme", "default")
            timeoutUntil = g.optLong("timeoutUntil")
        }
        val pinArr = body?.optJSONArray("pins")
        if (pinArr != null) {
            val list = ArrayList<GMsg>()
            for (i in 0 until pinArr.length()) pinArr.optJSONObject(i)?.toGMsg()?.let { list.add(it) }
            pins = list
        }
        val arr = body?.optJSONArray("messages")
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val m = arr.optJSONObject(i)?.toGMsg() ?: continue
                if (messages.none { it.n == m.n }) messages.add(m)
            }
            messages.sortBy { it.n }
        }
        latest = maxOf(latest, body?.optInt("latest", latest) ?: latest)
        // old messages that were reacted to or deleted, and ones that vanished
        val changes = body?.optJSONArray("changes")
        if (changes != null) {
            for (i in 0 until changes.length()) {
                val c = changes.optJSONObject(i)?.toGMsg() ?: continue
                val idx = messages.indexOfFirst { it.n == c.n }
                if (idx >= 0) messages[idx] = c
            }
        }
        val removed = body?.optJSONArray("removed")
        if (removed != null && removed.length() > 0) {
            val removedSet = HashSet<Int>()
            for (i in 0 until removed.length()) removedSet.add(removed.optInt(i))
            messages.removeAll { it.n in removedSet }
        }
        rev = maxOf(rev, body?.optInt("rev", rev) ?: rev)
        if (body?.has("typingHash") == true) typingHash = body.optString("typingHash")
        val typing = body?.optJSONArray("typing")
        if (typing != null) {
            val names = ArrayList<String>()
            for (i in 0 until typing.length()) typing.optString(i).takeIf { it.isNotBlank() }?.let { names.add(it) }
            typingNames = names
        }
        hasOlder = (messages.minOfOrNull { it.n } ?: 1) > 1
    }

    suspend fun fetch() {
        val r = net.get("/candy/group/thread?gid=" + Uri.encode(gid) + "&after=" + latest + "&rev=" + rev)
        if (r.ok) apply(r.body) else if (r.status == 404) gone = true
    }

    PollingEffect(gid to Events.dmTick, { if (typingNames.isNotEmpty()) 1500L else if (Events.connected) 25_000L else 5000L }) {
        fetch()
    }

    fun loadOlder() {
        val first = messages.firstOrNull()?.n ?: return
        scope.launch {
            val r = net.get("/candy/group/thread?gid=" + Uri.encode(gid) + "&before=" + first)
            if (!r.ok) return@launch
            val arr = r.body?.optJSONArray("messages")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val m = arr.optJSONObject(i)?.toGMsg() ?: continue
                    if (messages.none { it.n == m.n }) messages.add(m)
                }
                messages.sortBy { it.n }
            }
            hasOlder = (messages.minOfOrNull { it.n } ?: 1) > 1
        }
    }

    // the newest message comes into view: always the first time, after that only if I was already near the end (or it is mine)
    val lastN = messages.lastOrNull()?.n
    val lastMine = messages.lastOrNull()?.mine == true
    LaunchedEffect(lastN) {
        if (lastN == null) return@LaunchedEffect
        val lastIndex = messages.size - 1 + (if (hasOlder) 1 else 0)
        val visibleEnd = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        if (!scrolledOnce) {
            listState.scrollToItem(lastIndex)
            scrolledOnce = true
        } else if (lastMine || visibleEnd >= lastIndex - 3) {
            listState.animateScrollToItem(lastIndex)
        }
    }

    val bubbleShown = typingNames.isNotEmpty() && ChatPrefs.typingStyle(ctx) == "bubble"
    LaunchedEffect(bubbleShown) {
        if (bubbleShown && scrolledOnce) {
            val last = listState.layoutInfo.totalItemsCount - 1
            val visibleEnd = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            if (last >= 0 && visibleEnd >= last - 2) listState.animateScrollToItem(last)
        }
    }

    // no notification for the chat I am looking at, and its old one goes away
    DisposableEffect(gid) {
        PushState.openChat = key
        Push.cancel(ctx, key)
        onDispose { if (PushState.openChat == key) PushState.openChat = null }
    }
    DisposableEffect(Unit) {
        onDispose {
            recorder.cancel()
            VoicePlayer.stop()
        }
    }

    // "typing..." for the others, while I have something written
    val typingNow = input.isNotBlank()
    LaunchedEffect(typingNow) {
        while (typingNow) {
            net.post("/candy/group/typing", JSONObject().put("gid", gid))
            delay(3000)
        }
    }

    // ───── actions ─────
    fun addMentions(body: JSONObject, text: String) {
        val hashes = JSONArray()
        for ((n, h) in mentionPicks) if (text.contains("@" + n)) hashes.put(bareHash(h))
        body.put("mentions", hashes)
        if (mentionAllPicked && text.contains("@all")) body.put("mentionAll", true)
    }

    fun addSent(body: JSONObject?) {
        val m = body?.optJSONObject("message")?.toGMsg() ?: return
        if (messages.none { it.n == m.n }) messages.add(m)
        latest = maxOf(latest, m.n)
    }

    fun failed(status: Int, text: String) {
        error = text
        if (status == 404) gone = true
    }

    fun sendText() {
        val text = input.trim()
        if (text.isEmpty() || busy) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val edited = editing
        if (edited != null) {
            scope.launch {
                busy = true
                error = ""
                val r = net.post("/candy/group/edit", JSONObject().put("gid", gid).put("n", edited.n).put("text", text))
                busy = false
                if (r.ok) {
                    val c = r.body?.optJSONObject("message")?.toGMsg()
                    val idx = messages.indexOfFirst { it.n == edited.n }
                    if (c != null && idx >= 0) messages[idx] = c
                    editing = null
                    input = ""
                } else {
                    failed(r.status, r.message(ctx))
                }
            }
            return
        }
        val quoted = replyTo
        scope.launch {
            busy = true
            error = ""
            val body = JSONObject().put("gid", gid).put("text", text)
            if (quoted != null) body.put("reply", quoted.n)
            addMentions(body, text)
            val r = net.post("/candy/group/send", body)
            busy = false
            if (r.ok) {
                addSent(r.body)
                input = ""
                replyTo = null
                mentionPicks.clear()
                mentionAllPicked = false
            } else {
                failed(r.status, r.message(ctx))
            }
        }
    }

    // a picture: shrunk on the phone, uploaded, then sent (what is in the box becomes its caption)
    fun sendPicture(uri: Uri) {
        if (busy) return
        val caption = input.trim()
        val quoted = replyTo
        scope.launch {
            busy = true
            error = ""
            val bytes = withContext(Dispatchers.IO) { PostImagePrep.prepare(ctx, uri) }
            if (bytes == null) {
                busy = false
                error = ctx.getString(R.string.chat_image_failed)
                return@launch
            }
            val up = net.post("/candy/group/image/upload", JSONObject().put("image", Base64.encodeToString(bytes, Base64.NO_WRAP)))
            val imageId = up.body?.optString("id").orEmpty()
            if (!up.ok || imageId.isEmpty()) {
                busy = false
                failed(up.status, up.message(ctx))
                return@launch
            }
            val body = JSONObject().put("gid", gid).put("text", caption).put("image", JSONObject().put("id", imageId))
            if (quoted != null) body.put("reply", quoted.n)
            addMentions(body, caption)
            val r = net.post("/candy/group/send", body)
            busy = false
            if (r.ok) {
                addSent(r.body)
                pendingImage = null
                input = ""
                replyTo = null
            } else {
                failed(r.status, r.message(ctx))
            }
        }
    }

    fun sendSticker(id: String) {
        val quoted = replyTo
        scope.launch {
            busy = true
            error = ""
            val body = JSONObject().put("gid", gid).put("sticker", id)
            if (quoted != null) body.put("reply", quoted.n)
            val r = net.post("/candy/group/send", body)
            busy = false
            if (r.ok) {
                addSent(r.body)
                replyTo = null
            } else {
                failed(r.status, r.message(ctx))
            }
        }
    }

    fun send() {
        val picked = pendingImage
        if (picked != null) sendPicture(picked) else sendText()
    }

    fun react(m: GMsg, emoji: String) {
        scope.launch {
            val r = net.post("/candy/group/react", JSONObject().put("gid", gid).put("n", m.n).put("emoji", emoji))
            if (r.ok) {
                val c = r.body?.optJSONObject("message")?.toGMsg()
                val idx = messages.indexOfFirst { it.n == m.n }
                if (c != null && idx >= 0) messages[idx] = c
            } else {
                failed(r.status, r.message(ctx))
            }
        }
    }

    fun deleteMsg(m: GMsg) {
        scope.launch {
            val r = net.post("/candy/group/delete", JSONObject().put("gid", gid).put("n", m.n))
            if (r.ok) fetch() else failed(r.status, r.message(ctx))
        }
    }

    fun replaceFrom(body: JSONObject?) {
        val c = body?.optJSONObject("message")?.toGMsg() ?: return
        val idx = messages.indexOfFirst { it.n == c.n }
        if (idx >= 0) messages[idx] = c
    }

    fun votePoll(m: GMsg, choice: List<Int>) {
        scope.launch {
            val arr = JSONArray()
            for (c in choice) arr.put(c)
            val r = net.post("/candy/group/vote", JSONObject().put("gid", gid).put("n", m.n).put("choice", arr))
            if (r.ok) replaceFrom(r.body) else failed(r.status, r.message(ctx))
        }
    }

    fun closePoll(m: GMsg) {
        scope.launch {
            val r = net.post("/candy/group/pollclose", JSONObject().put("gid", gid).put("n", m.n))
            if (r.ok) replaceFrom(r.body) else failed(r.status, r.message(ctx))
        }
    }

    fun createPoll(q: String, options: List<String>, multi: Boolean) {
        scope.launch {
            busy = true
            error = ""
            val arr = JSONArray()
            for (o in options) arr.put(o)
            val r = net.post("/candy/group/poll", JSONObject().put("gid", gid).put("q", q).put("options", arr).put("multi", multi))
            busy = false
            if (r.ok) addSent(r.body) else failed(r.status, r.message(ctx))
        }
    }

    // "delete for me": it goes from my screen only
    fun hideMsg(m: GMsg) {
        scope.launch {
            val r = net.post("/candy/group/hide", JSONObject().put("gid", gid).put("n", m.n))
            if (r.ok) {
                messages.removeAll { it.n == m.n }
                pins = pins.filter { it.n != m.n }
            } else {
                failed(r.status, r.message(ctx))
            }
        }
    }

    // searching inside the group
    LaunchedEffect(query, searching) {
        if (!searching) return@LaunchedEffect
        val q = query.trim()
        if (q.length < 2) {
            hits = emptyList()
            return@LaunchedEffect
        }
        delay(300)
        val r = net.get("/candy/group/search?gid=" + Uri.encode(gid) + "&q=" + Uri.encode(q))
        val arr = r.body?.optJSONArray("hits")
        if (r.ok && arr != null) {
            val list = ArrayList<GHit>()
            for (k in 0 until arr.length()) {
                val o = arr.optJSONObject(k) ?: continue
                list.add(GHit(o.optInt("n"), o.optBoolean("mine"), o.optString("text"), o.optLong("at"), o.optString("senderName")))
            }
            hits = list
        }
    }

    // my mute ends by itself: the box to write in opens again
    LaunchedEffect(timeoutUntil) {
        if (timeoutUntil > 0L) {
            val wait = timeoutUntil - System.currentTimeMillis()
            if (wait > 0L) delay(wait + 500L)
            timeoutUntil = 0L
        }
    }

    fun pinAction(m: GMsg) {
        scope.launch {
            val on = pins.none { it.n == m.n }
            val r = net.post(if (on) "/candy/group/pin" else "/candy/group/unpin", JSONObject().put("gid", gid).put("n", m.n))
            if (r.ok) fetch() else failed(r.status, r.message(ctx))
        }
    }

    // scroll to a message (a pinned one, say), fetching the stretch around it when it is not loaded yet
    fun jumpTo(n: Int) {
        scope.launch {
            var idx = messages.indexOfFirst { it.n == n }
            if (idx < 0) {
                val r = net.get("/candy/group/thread?gid=" + Uri.encode(gid) + "&around=" + n)
                val arr = r.body?.optJSONArray("messages")
                if (r.ok && arr != null) {
                    for (k in 0 until arr.length()) {
                        val m = arr.optJSONObject(k)?.toGMsg() ?: continue
                        if (messages.none { it.n == m.n }) messages.add(m)
                    }
                    messages.sortBy { it.n }
                    hasOlder = (messages.minOfOrNull { it.n } ?: 1) > 1
                }
                idx = messages.indexOfFirst { it.n == n }
            }
            if (idx >= 0) listState.animateScrollToItem(idx + (if (hasOlder) 1 else 0))
        }
    }

    // the people I can @mention are loaded the first time an @ is typed
    val mentionMatch = Regex("(^|\\s)@([^\\s@]*)$").find(input)
    val mentionQuery = mentionMatch?.groupValues?.get(2)
    val wantsMention = mentionQuery != null
    LaunchedEffect(wantsMention) {
        if (wantsMention && candidates.isEmpty()) {
            val r = net.get("/candy/group/info?gid=" + Uri.encode(gid))
            val arr = r.body?.optJSONArray("members")
            if (r.ok && arr != null) {
                val list = ArrayList<Pair<String, String>>()
                for (k in 0 until arr.length()) {
                    val o = arr.optJSONObject(k) ?: continue
                    val realName = o.optString("realName").ifEmpty { o.optString("name") }
                    if (!o.optBoolean("you") && realName.isNotBlank()) list.add(realName to o.optString("hash"))
                }
                candidates = list
            }
        }
    }
    // ───── photos ─────
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) pendingImage = uri
    }
    LaunchedEffect(pendingImage) {
        val picked = pendingImage
        pendingPreview = if (picked == null) null else withContext(Dispatchers.IO) { ChatImagePreview.load(ctx, picked) }
    }

    // ───── voice messages ─────
    fun startRecording() {
        if (recorder.start()) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            recording = true
            recPaused = false
            limitReached = false
            recElapsed = 0L
            amps.clear()
            error = ""
        } else {
            error = ctx.getString(R.string.voice_record_failed)
        }
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRecording() else error = ctx.getString(R.string.voice_no_permission)
    }
    fun onMicClick() {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startRecording()
        } else {
            micPermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    fun discardVoice() {
        recorder.cancel()
        recording = false
        recPaused = false
        limitReached = false
        amps.clear()
    }
    fun sendVoice() {
        val done = recorder.finish()
        recording = false
        recPaused = false
        limitReached = false
        amps.clear()
        if (done == null || done.second < 1000L) {
            done?.first?.delete()
            error = ctx.getString(R.string.voice_too_short)
            return
        }
        val quoted = replyTo
        scope.launch {
            busy = true
            error = ""
            val bytes = withContext(Dispatchers.IO) { done.first.readBytes() }
            val up = net.post("/candy/group/voice/upload", JSONObject().put("audio", Base64.encodeToString(bytes, Base64.NO_WRAP)))
            val voiceId = up.body?.optString("id").orEmpty()
            if (!up.ok || voiceId.isEmpty()) {
                busy = false
                failed(up.status, up.message(ctx))
                done.first.delete()
                return@launch
            }
            val body = JSONObject().put("gid", gid).put("voice", JSONObject().put("id", voiceId).put("ms", done.second))
            if (quoted != null) body.put("reply", quoted.n)
            val r = net.post("/candy/group/send", body)
            busy = false
            done.first.delete()
            if (r.ok) {
                addSent(r.body)
                replyTo = null
            } else {
                failed(r.status, r.message(ctx))
            }
        }
    }
    LaunchedEffect(recording, recPaused) {
        while (recording) {
            recElapsed = recorder.elapsedMs
            if (!recPaused) {
                amps.add((recorder.amplitude / 32767f).coerceIn(0f, 1f))
                if (amps.size > 40) amps.removeAt(0)
                if (recElapsed >= VOICE_MAX_MS) {
                    recorder.pause()
                    recPaused = true
                    limitReached = true
                }
            }
            delay(100)
        }
    }

    // ───── the screen ─────
    if (gone) {
        Column(
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            GroupAvatar(72.dp)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.group_gone), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBack) { Text(stringResource(R.string.back)) }
        }
        return
    }

    val busyColor = MaterialTheme.colorScheme.onSurfaceVariant
    val theme = chatThemeOf(themeId)
    Column(
        Modifier
            .fillMaxSize()
            .then(
                (if (MaterialTheme.colorScheme.background.luminance() < 0.5f) theme.bgDark else theme.bg)
                    ?.let { Modifier.background(it) } ?: Modifier.background(MaterialTheme.colorScheme.background),
            )
            .themeArt(theme)
            .then(
                if (theme.tint != null) {
                    Modifier.background(Brush.verticalGradient(listOf(theme.tint.copy(alpha = 0.28f), Color.Transparent)))
                } else {
                    Modifier
                },
            )
            .imePadding(),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
            Row(
                Modifier.weight(1f).clip(MaterialTheme.shapes.medium).clickable(onClick = onOpenInfo).padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GroupAvatar(40.dp, gid = gid, version = avatarV, token = net.token)
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        if (typingNames.isNotEmpty()) stringResource(R.string.group_typing, typingNames.joinToString(", ")) else stringResource(R.string.group_members_count, count),
                        style = MaterialTheme.typography.bodySmall, color = busyColor, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            AppIconButton(Icons.Rounded.Search, stringResource(R.string.chat_search_hint), { searching = !searching; query = ""; hits = emptyList() })
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(CandyBrand.hairline()))
        if (searching) {
            Field(
                stringResource(R.string.chat_search_hint), query, { query = it.take(40) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        if (pins.isNotEmpty() && !searching) {
            Row(
                Modifier.fillMaxWidth().clickable { pinsOpen = true }.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Rounded.PushPin, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.group_pinned_count, pins.size), style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                    )
                    Text(gSnippet(ctx, pins.first()), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(CandyBrand.hairline()))
        }

        if (searching) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (hits.isEmpty() && query.trim().length >= 2) item { Muted(stringResource(R.string.chat_search_none)) }
                items(hits) { h ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth().clickable { searching = false; query = ""; hits = emptyList(); jumpTo(h.n) },
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Muted((if (h.mine) stringResource(R.string.nav_me) else h.name) + " · " + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(h.at)))
                            Text(h.text, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        } else LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
            if (hasOlder) {
                item(key = "older") {
                    Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                        TextButton(onClick = { loadOlder() }) { Text(stringResource(R.string.group_load_older)) }
                    }
                }
            }
            itemsIndexed(messages, key = { _, m -> m.n }) { i, m ->
                val prev = messages.getOrNull(i - 1)
                val next = messages.getOrNull(i + 1)
                if (prev == null || dayOf(prev.at) != dayOf(m.at)) DayChip(m.at)
                if (m.blockedHidden) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            stringResource(R.string.group_blocked_msg), style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), fontStyle = FontStyle.Italic,
                        )
                    }
                } else if (m.sys != null) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            groupSysText(ctx, m.sys, m.sysValue, m.mine, m.actorName, m.targetName),
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    val joinsPrev = prev != null && prev.sys == null && prev.mine == m.mine && prev.senderHash == m.senderHash && dayOf(prev.at) == dayOf(m.at)
                    val joinsNext = next != null && next.sys == null && next.mine == m.mine && next.senderHash == m.senderHash && dayOf(next.at) == dayOf(m.at)
                    val big = 18.dp
                    val small = 5.dp
                    val shape = if (m.mine) {
                        RoundedCornerShape(topStart = big, topEnd = if (joinsPrev) small else big, bottomEnd = if (joinsNext) small else big, bottomStart = big)
                    } else {
                        RoundedCornerShape(topStart = if (joinsPrev) small else big, topEnd = big, bottomEnd = big, bottomStart = if (joinsNext) small else big)
                    }
                    val bubbleColor = if (m.mine) (theme.mine ?: MaterialTheme.colorScheme.primary) else if (m.mentionsMe && theme.other == null) MaterialTheme.colorScheme.primaryContainer else (theme.other ?: MaterialTheme.colorScheme.surfaceContainerHigh)
                    val textColor = if (m.mine) (theme.onMine ?: MaterialTheme.colorScheme.onPrimary) else if (m.mentionsMe && theme.other == null) MaterialTheme.colorScheme.onPrimaryContainer else (theme.onOther ?: MaterialTheme.colorScheme.onSurface)
                    Row(
                        Modifier.fillMaxWidth().padding(top = if (joinsPrev) 2.dp else 8.dp),
                        horizontalArrangement = if (m.mine) Arrangement.End else Arrangement.Start,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        if (!m.mine) {
                            Box(Modifier.width(34.dp)) {
                                if (!joinsNext) {
                                    Avatar(m.senderHash, net.token, 30.dp, modifier = Modifier.clickable { onOpenProfile(m.senderHash) })
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                        }
                        Column(horizontalAlignment = if (m.mine) Alignment.End else Alignment.Start, modifier = Modifier.weight(1f, fill = false)) {
                            if (!m.mine && !joinsPrev) {
                                Row(
                                    Modifier.padding(start = 10.dp, bottom = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        m.senderName.ifBlank { m.senderHash }, style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f, fill = false), maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    )
                                    if (m.rankName.isNotBlank()) RankChip(m.rankName, m.rankColor)
                                }
                            }
                            val stickerId = m.stickerId
                            if (stickerId != null && !m.deleted) {
                                Column(horizontalAlignment = if (m.mine) Alignment.End else Alignment.Start) {
                                    if (m.forwarded) ForwardedLabel(MaterialTheme.colorScheme.onSurfaceVariant)
                                    StickerImage(
                                        stickerId, net.token, 120.dp,
                                        Modifier.combinedClickable(
                                            onClick = {},
                                            onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); selected = m },
                                        ),
                                    )
                                }
                            } else Surface(
                                shape = shape,
                                color = bubbleColor,
                                modifier = Modifier
                                    .widthIn(max = 300.dp)
                                    .clip(shape)
                                    .combinedClickable(
                                        onClick = { },
                                        onLongClick = {
                                            if (!m.deleted) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                selected = m
                                            }
                                        },
                                    ),
                            ) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (m.deleted) {
                                        Text(
                                            if (m.mine) stringResource(R.string.msg_deleted_mine) else stringResource(R.string.msg_deleted_theirs, m.senderName.ifBlank { m.senderHash }),
                                            color = textColor.copy(alpha = 0.75f), style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic,
                                        )
                                    } else {
                                        if (m.forwarded) ForwardedLabel(textColor.copy(alpha = 0.8f))
                                        if (m.replyN > 0) {
                                            val snippet = when (m.replyKind) {
                                                "voice" -> "🎤 " + stringResource(R.string.chat_kind_voice)
                                                "image" -> "📷 " + stringResource(R.string.chat_kind_image)
                                                "sticker" -> "😊 " + stringResource(R.string.chat_kind_sticker)
                                                "loop" -> "🎬 " + stringResource(R.string.chat_kind_loop)
                                                "track" -> "🖼️ " + stringResource(R.string.chat_kind_track)
                                                "poll" -> "📊 " + m.replyText
                                                else -> m.replyText
                                            }
                                            Box(
                                                Modifier
                                                    .clip(MaterialTheme.shapes.extraSmall)
                                                    .background(Color(0x22000000))
                                                    .clickable {
                                                        val idx = messages.indexOfFirst { it.n == m.replyN }
                                                        if (idx >= 0) scope.launch { listState.animateScrollToItem(idx + (if (hasOlder) 1 else 0)) }
                                                    }
                                                    .padding(6.dp),
                                            ) {
                                                Column {
                                                    Text(
                                                        if (m.replyMine) stringResource(R.string.nav_me) else m.replyWho,
                                                        color = textColor, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold,
                                                    )
                                                    Text(snippet, color = textColor, style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                        val vms = m.voiceMs
                                        if (vms != null) VoiceBubble(net, key, m.n, vms, textColor)
                                        if (m.hasImage) {
                                            ChatImage(
                                                net = net,
                                                peerHash = key,
                                                n = m.n,
                                                w = m.imageW,
                                                h = m.imageH,
                                                onClick = { imageMsg = m },
                                                onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); selected = m },
                                            )
                                        }
                                        val loopId = m.loopId
                                        if (loopId != null) {
                                            if (m.loopGone) {
                                                Text(stringResource(R.string.chat_loop_gone), color = textColor, style = MaterialTheme.typography.bodySmall)
                                            } else {
                                                Box(
                                                    Modifier
                                                        .width(150.dp)
                                                        .clip(MaterialTheme.shapes.small)
                                                        .combinedClickable(
                                                            onClick = { onOpenLoop(m.loopOwnerHash, loopId) },
                                                            onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); selected = m },
                                                        ),
                                                ) {
                                                    PostImage(loopId, net.token, true, 1f)
                                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.align(Alignment.BottomStart).padding(6.dp).size(24.dp))
                                                }
                                                Text(m.loopOwnerName.ifBlank { m.loopOwnerHash }, color = textColor, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        val trackId = m.trackId
                                        if (trackId != null) {
                                            if (m.trackGone) {
                                                Text(stringResource(R.string.chat_track_gone), color = textColor, style = MaterialTheme.typography.bodySmall)
                                            } else {
                                                Column(
                                                    Modifier
                                                        .width(180.dp)
                                                        .clip(MaterialTheme.shapes.small)
                                                        .combinedClickable(
                                                            onClick = { onOpenPost(trackId) },
                                                            onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); selected = m },
                                                        ),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    if (m.trackHasImage) PostImage(trackId, net.token, true, 1f)
                                                    Text(m.trackOwnerName.ifBlank { m.trackOwnerHash }, color = textColor, style = MaterialTheme.typography.labelSmall)
                                                    if (m.trackCaption.isNotBlank()) {
                                                        Text(m.trackCaption, color = textColor, style = MaterialTheme.typography.bodySmall, maxLines = 3)
                                                    }
                                                }
                                            }
                                        }
                                        val pollModel = m.poll
                                        if (pollModel != null) PollBlock(pollModel, textColor) { choice -> votePoll(m, choice) }
                                        if (m.text.isNotEmpty()) {
                                            Text(
                                                mentionText(m.text, m.mentionNames, m.mentionAll, if (m.mine) textColor else MaterialTheme.colorScheme.primary),
                                                color = textColor, style = MaterialTheme.typography.bodyLarge,
                                            )
                                        }
                                    }
                                    Text(
                                        (if (m.edited) stringResource(R.string.msg_edited) + " · " else "") + DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(m.at)),
                                        color = textColor.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.align(Alignment.End),
                                    )
                                }
                            }
                            if (m.reactions.isNotEmpty()) {
                                Row(Modifier.padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for ((emoji, c) in m.reactions) {
                                        val mineChip = emoji == m.myReaction
                                        Surface(
                                            shape = CircleShape,
                                            color = if (mineChip) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier.clip(CircleShape).clickable { react(m, if (mineChip) "" else emoji) },
                                        ) {
                                            Text(
                                                if (c > 1) "$emoji $c" else emoji, style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (typingNames.isNotEmpty() && ChatPrefs.typingStyle(ctx) == "bubble") {
                item(key = "typing") {
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (typingHash.isNotBlank()) Avatar(typingHash, net.token, 30.dp)
                        TypingBubbleView(
                            shape = ChatPrefs.typingShape(ctx, key),
                            bubble = theme.other ?: MaterialTheme.colorScheme.surfaceContainerHigh,
                            dot = theme.onOther ?: MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // ───── what I write ─────
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ErrorText(error)
            val editingNow = editing
            if (editingNow != null) {
                ComposerNote(Icons.Rounded.Edit, stringResource(R.string.msg_editing), editingNow.text.take(80)) { editing = null; input = "" }
            }
            val quoted = replyTo
            if (quoted != null && editingNow == null) {
                val quotedText = gSnippet(ctx, quoted).take(80)
                ComposerNote(
                    Icons.AutoMirrored.Rounded.Reply,
                    stringResource(R.string.chat_replying, if (quoted.mine) stringResource(R.string.nav_me) else quoted.senderName.ifBlank { quoted.senderHash }),
                    quotedText,
                ) { replyTo = null }
            }
            if (!canPost || timeoutUntil > 0L) {
                Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (timeoutUntil > 0L) stringResource(R.string.group_timed_out, DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(timeoutUntil))) else stringResource(R.string.group_read_only),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp),
                    )
                }
            } else if (recording) {
                if (limitReached) Muted(stringResource(R.string.voice_limit))
                RecordingBar(
                    elapsedMs = recElapsed,
                    amps = amps,
                    paused = recPaused,
                    limitReached = limitReached,
                    onDelete = { discardVoice() },
                    onTogglePause = {
                        if (recPaused) {
                            recorder.resume()
                            recPaused = false
                        } else {
                            recorder.pause()
                            recPaused = true
                        }
                    },
                    onSend = { sendVoice() },
                )
            } else {
                if (mentionQuery != null) {
                    val q = mentionQuery.lowercase()
                    val suggestions = ArrayList<Triple<String, String, Boolean>>()
                    if (isStaff && "all".startsWith(q)) suggestions.add(Triple("all", "", true))
                    for ((n, h) in candidates) if (q.isEmpty() || n.lowercase().contains(q)) suggestions.add(Triple(n, h, false))
                    if (suggestions.isNotEmpty()) {
                        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                for ((n, h, isAll) in suggestions.take(5)) {
                                    Row(
                                        Modifier.fillMaxWidth().clickable {
                                            val start = input.length - (mentionQuery.length + 1)
                                            input = input.substring(0, start) + "@" + n + " "
                                            if (isAll) mentionAllPicked = true else mentionPicks.add(n to h)
                                        }.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        if (isAll) GroupAvatar(32.dp) else Avatar(h, net.token, 32.dp)
                                        Text(if (isAll) "@all  " + stringResource(R.string.group_mention_all) else n, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }
                if (pendingImage != null) {
                    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        val preview = pendingPreview
                        if (preview != null) {
                            Image(
                                bitmap = preview.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(72.dp).clip(MaterialTheme.shapes.small),
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Muted(stringResource(R.string.chat_image_ready), Modifier.weight(1f))
                        AppIconButton(Icons.Rounded.Close, null, { pendingImage = null })
                    }
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val barColor = theme.other ?: MaterialTheme.colorScheme.surfaceContainerHigh
                    val onBar = theme.onOther ?: MaterialTheme.colorScheme.onSurface
                    val onBarMuted = (theme.onOther ?: MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.72f)
                    val accent = theme.mine ?: MaterialTheme.colorScheme.primary
                    val onAccent = theme.onMine ?: MaterialTheme.colorScheme.onPrimary
                    Surface(shape = MaterialTheme.shapes.extraLarge, color = barColor, modifier = Modifier.weight(1f)) {
                        Row(Modifier.padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f).padding(vertical = 10.dp)) {
                                if (input.isEmpty()) Text(stringResource(R.string.chat_hint), color = onBarMuted)
                                BasicTextField(
                                    value = input,
                                    onValueChange = { input = it.take(1000) },
                                    textStyle = LocalTextStyle.current.copy(color = onBar),
                                    cursorBrush = SolidColor(accent),
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (editing == null) {
                                AppIconButton(Icons.Rounded.EmojiEmotions, null, { showStickers = true }, tint = onBarMuted)
                                AppIconButton(Icons.Rounded.Checklist, stringResource(R.string.group_poll_new), { pollDialog = true }, tint = onBarMuted)
                                AppIconButton(Icons.Rounded.Image, null, { pickImage.launch("image/*") }, tint = onBarMuted)
                            }
                        }
                    }
                    val canPost = !busy && (input.isNotBlank() || pendingImage != null)
                    val showMic = input.isBlank() && pendingImage == null
                    Surface(
                        shape = CircleShape,
                        color = if (canPost || showMic) accent else barColor,
                        modifier = Modifier.size(48.dp).clickable(enabled = canPost || (showMic && !busy)) { if (showMic) onMicClick() else send() },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (showMic) Icons.Rounded.Mic else Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                tint = if (canPost || showMic) onAccent else onBarMuted,
                            )
                        }
                    }
                }
            }
        }
    }

    // ───── what a long press opens ─────
    val sel = selected
    if (sel != null) {
        AlertDialog(
            onDismissRequest = { selected = null },
            confirmButton = {},
            text = {
                Column {
                    ReactionRow(onPick = { e -> selected = null; react(sel, e) }, onMore = { morePicker = sel; selected = null })
                    GroupAction(Icons.AutoMirrored.Rounded.Reply, stringResource(R.string.msg_action_reply)) { replyTo = sel; selected = null }
                    if (canPin) {
                        GroupAction(Icons.Rounded.PushPin, stringResource(if (pins.any { it.n == sel.n }) R.string.group_unpin else R.string.group_pin)) {
                            selected = null
                            pinAction(sel)
                        }
                    }
                    if (sel.text.isNotBlank()) {
                        GroupAction(Icons.Rounded.ContentCopy, stringResource(R.string.msg_action_copy)) { clipboard.setText(AnnotatedString(sel.text)); selected = null }
                    }
                    if (!sel.mine) {
                        GroupAction(Icons.Rounded.Person, stringResource(R.string.group_view_profile)) { selected = null; onOpenProfile(sel.senderHash) }
                    }
                    if (sel.mine && sel.voiceMs == null && !sel.hasImage && sel.poll == null && sel.text.isNotBlank() && System.currentTimeMillis() - sel.at < 15 * 60_000L) {
                        GroupAction(Icons.Rounded.Edit, stringResource(R.string.msg_action_edit)) { editing = sel; input = sel.text; replyTo = null; selected = null }
                    }
                    if (sel.text.isNotBlank()) {
                        GroupAction(Icons.AutoMirrored.Rounded.Reply, stringResource(R.string.msg_action_forward)) { forwarding = sel; selected = null }
                    }
                    if (sel.poll != null && !sel.poll.closed && (sel.mine || isStaff)) {
                        GroupAction(Icons.Rounded.Check, stringResource(R.string.group_close_poll)) { selected = null; closePoll(sel) }
                    }
                    if (sel.mine || isStaff) {
                        GroupAction(Icons.Rounded.Visibility, stringResource(R.string.group_action_seen)) { seenFor = sel; selected = null }
                    }
                    GroupAction(Icons.Rounded.Delete, stringResource(R.string.group_action_hide)) { selected = null; hideMsg(sel) }
                    if (sel.mine || myRole != "member") {
                        GroupAction(Icons.Rounded.Delete, stringResource(R.string.msg_action_delete), danger = true) { deleting = sel; selected = null }
                    }
                }
            },
        )
    }
    if (showStickers) {
        StickerPicker(
            net = net,
            onPick = { id ->
                showStickers = false
                sendSticker(id)
            },
            onDismiss = { showStickers = false },
        )
    }
    val fwd = forwarding
    if (fwd != null) GroupForwardDialog(net, gid, fwd.text) { forwarding = null }
    val seen = seenFor
    if (seen != null) GroupSeenDialog(net, gid, seen.n) { seenFor = null }
    if (pollDialog) {
        PollCreateDialog(onDismiss = { pollDialog = false }) { q, options, multi ->
            pollDialog = false
            createPoll(q, options, multi)
        }
    }
    if (pinsOpen) {
        AlertDialog(
            onDismissRequest = { pinsOpen = false },
            title = { Text(stringResource(R.string.group_pinned_count, pins.size)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (pm in pins) {
                        Row(
                            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable { pinsOpen = false; jumpTo(pm.n) }.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (pm.mine) stringResource(R.string.nav_me) else pm.senderName.ifBlank { pm.senderHash },
                                    style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                                )
                                Text(gSnippet(ctx, pm), style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            if (canPin) AppIconButton(Icons.Rounded.Close, stringResource(R.string.group_unpin), { pinAction(pm) })
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { pinsOpen = false }) { Text(stringResource(R.string.group_close)) } },
        )
    }
    val more = morePicker
    if (more != null) {
        EmojiPickerDialog(onPick = { e -> morePicker = null; react(more, e) }, onDismiss = { morePicker = null })
    }
    val del = deleting
    if (del != null) {
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.group_delete_msg_title)) },
            text = { Text(stringResource(R.string.group_delete_msg_text)) },
            confirmButton = {
                TextButton(onClick = { deleting = null; deleteMsg(del) }) {
                    Text(stringResource(R.string.msg_action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    val viewing = imageMsg
    if (viewing != null) ImageViewer(net, key, viewing.n) { imageMsg = null }
}

@Composable
private fun GroupAction(icon: ImageVector, label: String, danger: Boolean = false, onClick: () -> Unit) {
    val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, contentDescription = null, tint = color)
        Text(label, color = color, style = MaterialTheme.typography.bodyLarge)
    }
}

// ───────────────────────── group info ─────────────────────────

private class GMember(
    val name: String,
    val hash: String,
    val verified: Boolean,
    val badge: Badge?,
    val role: String,
    val you: Boolean,
    val rankName: String,
    val rankColor: Int?,
    val timeout: Long,
    val realName: String,
)

private class GRank(val id: String, val name: String, val color: Int?)

private val RANK_SWATCHES = listOf(
    0x3DDC97, 0x58C4FF, 0x9E7BE6, 0xF59AD1, 0xFF6B6B, 0xF5A524, 0xF7D84A, 0x8DB84A, 0xFFFFFF, 0x8B8D98,
)

/** What members may do in a group, set by the owner: the key of the setting and its label. */
private val GROUP_PERMS = listOf(
    "members" to R.string.group_perm_members,
    "info" to R.string.group_perm_info,
    "photo" to R.string.group_perm_photo,
    "stats" to R.string.group_perm_stats,
    "invite" to R.string.group_perm_invite,
    "pin" to R.string.group_perm_pin,
    "post" to R.string.group_perm_post,
)

/** A rank, like the tag of a profile but smaller, shown beside a name inside the group only. */
@Composable
internal fun RankChip(text: String, color: Int?) {
    val c = if (color != null) Color(0xFF000000.toInt() or color) else MaterialTheme.colorScheme.primary
    Box(
        Modifier
            .clip(CircleShape)
            .background(c.copy(alpha = 0.16f))
            .border(1.dp, c.copy(alpha = 0.55f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 1.dp),
    ) { Text(text, color = c, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1) }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, tint: Color = MaterialTheme.colorScheme.onSurface, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Text(label, color = tint, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}

/** A few choices as pills, one of them selected. */
@Composable
private fun ChoicePills(options: List<Pair<String, Int>>, value: String, onPick: (String) -> Unit) {
    Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for ((mode, res) in options) {
            val on = value == mode
            Surface(
                shape = CircleShape,
                color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.clip(CircleShape).clickable { if (!on) onPick(mode) },
            ) {
                Text(
                    stringResource(res),
                    color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
        }
    }
}

/** One thing members can be allowed to do: only the owner and admins, or everyone. */
@Composable
private fun PermRow(label: String, value: String, onPick: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((mode, res) in listOf("admins" to R.string.group_perm_admins, "all" to R.string.group_perm_all)) {
                val on = value == mode
                Surface(
                    shape = CircleShape,
                    color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.clip(CircleShape).clickable { if (!on) onPick(mode) },
                ) {
                    Text(
                        stringResource(res),
                        color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun GroupInfoScreen(
    net: Net,
    gid: String,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onLeft: () -> Unit,
) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var avatarV by remember { mutableStateOf(0) }
    var myRole by remember { mutableStateOf("member") }
    var canManage by remember { mutableStateOf(false) }
    var canInfo by remember { mutableStateOf(false) }
    var canPhoto by remember { mutableStateOf(false) }
    var canStats by remember { mutableStateOf(false) }
    var canInvite by remember { mutableStateOf(false) }
    var isStaff by remember { mutableStateOf(false) }
    var perms by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var count by remember { mutableStateOf(0) }
    var muted by remember { mutableStateOf(false) }
    var mentionsOnly by remember { mutableStateOf(false) }
    var approval by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf(0) }
    var requestsOpen by remember { mutableStateOf(false) }
    var bansOpen by remember { mutableStateOf(false) }
    var banToo by remember { mutableStateOf(false) }
    var members by remember { mutableStateOf<List<GMember>>(emptyList()) }
    var ranks by remember { mutableStateOf<List<GRank>>(emptyList()) }
    var inviteCode by remember { mutableStateOf<String?>(null) }
    var inviteOn by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var uploading by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }
    var statsOpen by remember { mutableStateOf(false) }
    var ranksOpen by remember { mutableStateOf(false) }
    var inviteOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }
    var editDesc by remember { mutableStateOf("") }
    var confirmLeave by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var menuFor by remember { mutableStateOf<String?>(null) }
    var confirmRemove by remember { mutableStateOf<GMember?>(null) }
    var rankFor by remember { mutableStateOf<GMember?>(null) }
    var themeId by remember { mutableStateOf("default") }
    var themeOpen by remember { mutableStateOf(false) }
    var disappear by remember { mutableStateOf(0L) }
    var allowPosts by remember { mutableStateOf(true) }
    var allowLoops by remember { mutableStateOf(true) }
    var disappearOpen by remember { mutableStateOf(false) }
    var timeoutFor by remember { mutableStateOf<GMember?>(null) }
    var transferFor by remember { mutableStateOf<GMember?>(null) }
    var nickFor by remember { mutableStateOf<GMember?>(null) }
    var nickDraft by remember { mutableStateOf("") }
    var typingShape by remember { mutableStateOf(ChatPrefs.typingShape(ctx, "group:" + gid)) }

    suspend fun load() {
        val r = net.get("/candy/group/info?gid=" + Uri.encode(gid))
        if (r.status == 404) {
            onLeft()
            return
        }
        if (!r.ok) return
        val g = r.body?.optJSONObject("group")
        if (g != null) {
            name = g.optString("name")
            desc = g.optString("desc")
            avatarV = g.optInt("avatarV")
            approval = g.optBoolean("approval")
            pending = g.optInt("pending")
            themeId = g.optString("theme", "default")
            disappear = g.optLong("disappear")
            allowPosts = g.optBoolean("allowPosts", true)
            allowLoops = g.optBoolean("allowLoops", true)
            myRole = g.optString("myRole", "member")
            canManage = g.optBoolean("canManage")
            canInfo = g.optBoolean("canInfo")
            canPhoto = g.optBoolean("canPhoto")
            canStats = g.optBoolean("canStats")
            canInvite = g.optBoolean("canInvite")
            isStaff = g.optBoolean("isStaff")
            count = g.optInt("count")
            val p = g.optJSONObject("perms")
            if (p != null) {
                val map = HashMap<String, String>()
                for ((key, _) in GROUP_PERMS) map[key] = p.optString(key, "admins")
                perms = map
            }
        }
        muted = r.body?.optBoolean("mute") == true
        mentionsOnly = r.body?.optBoolean("mentions") == true
        val inv = r.body?.optJSONObject("invite")
        inviteCode = inv?.optString("code")?.ifEmpty { null }
        inviteOn = inv?.optBoolean("on") == true
        val rk = r.body?.optJSONArray("ranks")
        val rankList = ArrayList<GRank>()
        if (rk != null) {
            for (i in 0 until rk.length()) {
                val o = rk.optJSONObject(i) ?: continue
                rankList.add(GRank(o.optString("id"), o.optString("name"), if (o.isNull("color")) null else o.optInt("color")))
            }
        }
        ranks = rankList
        val arr = r.body?.optJSONArray("members")
        val list = ArrayList<GMember>()
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val rank = o.optJSONObject("rank")
                list.add(
                    GMember(
                        name = o.optString("name"), hash = o.optString("hash"), verified = o.optBoolean("verified"),
                        badge = o.optJSONObject("badge").toBadge(), role = o.optString("role", "member"), you = o.optBoolean("you"),
                        rankName = rank?.optString("name").orEmpty(),
                        rankColor = if (rank == null || rank.isNull("color")) null else rank.optInt("color"),
                        timeout = o.optLong("timeout"),
                        realName = o.optString("realName"),
                    ),
                )
            }
        }
        members = list
    }

    LaunchedEffect(gid) { load() }

    fun act(path: String, body: JSONObject, then: (() -> Unit)? = null) {
        scope.launch {
            error = ""
            val r = net.post(path, body.put("gid", gid))
            if (r.ok) {
                if (then != null) then() else load()
            } else {
                error = r.message(ctx)
            }
        }
    }

    // the photo of the group: picked, made square and small on the phone, then sent
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                uploading = true
                error = ""
                val bytes = withContext(Dispatchers.IO) { AvatarUploader.prepare(ctx, uri) }
                if (bytes == null) {
                    error = ctx.getString(R.string.chat_image_failed)
                } else {
                    val r = net.post("/candy/group/avatar/set", JSONObject().put("gid", gid).put("image", Base64.encodeToString(bytes, Base64.NO_WRAP)))
                    if (r.ok) load() else error = r.message(ctx)
                }
                uploading = false
            }
        }
    }

    if (adding) {
        AddMembersScreen(
            net = net, gid = gid, exclude = members.map { bareHash(it.hash) }.toSet(),
            onBack = { adding = false },
            onDone = { adding = false; scope.launch { load() } },
        )
        return
    }
    if (statsOpen) {
        GroupStatsScreen(net, gid, { statsOpen = false }, onOpenProfile)
        return
    }
    if (requestsOpen) {
        GroupRequestsScreen(net, gid, { requestsOpen = false }, onOpenProfile) { scope.launch { load() } }
        return
    }
    if (bansOpen) {
        GroupBansScreen(net, gid, { bansOpen = false }, onOpenProfile)
        return
    }
    if (ranksOpen) {
        GroupRanksScreen(net, gid, ranks, { ranksOpen = false }) { scope.launch { load() } }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = LocalBarInset.current + 24.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
                Text(
                    stringResource(R.string.group_info), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GroupAvatar(
                    96.dp, gid = gid, version = avatarV, token = net.token,
                    modifier = Modifier.clip(CircleShape).clickable(enabled = canPhoto && !uploading) { pickPhoto.launch("image/*") },
                )
                if (canPhoto) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { pickPhoto.launch("image/*") }, enabled = !uploading) { Text(stringResource(R.string.group_photo_change)) }
                        if (avatarV > 0) {
                            TextButton(onClick = { act("/candy/group/avatar/remove", JSONObject()) }, enabled = !uploading) {
                                Text(stringResource(R.string.group_photo_remove), color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 24.dp), textAlign = TextAlign.Center)
                    if (canInfo) {
                        AppIconButton(Icons.Rounded.Edit, stringResource(R.string.group_edit), { editName = name; editDesc = desc; editing = true })
                    }
                }
                if (desc.isNotBlank()) {
                    Text(
                        desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp),
                    )
                }
                Muted(stringResource(R.string.group_members_count, count))
            }
        }
        item { Column(Modifier.padding(horizontal = 16.dp)) { ErrorText(error) } }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(if (muted) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications, contentDescription = null)
                    Text(stringResource(R.string.group_notify), style = MaterialTheme.typography.bodyLarge)
                }
                ChoicePills(
                    options = listOf("all" to R.string.group_notify_all, "mentions" to R.string.group_notify_mentions, "off" to R.string.group_notify_off),
                    value = if (muted) "off" else if (mentionsOnly) "mentions" else "all",
                ) { mode ->
                    muted = mode == "off"
                    mentionsOnly = mode == "mentions"
                    act("/candy/group/settings", JSONObject().put("mute", muted).put("mentions", mentionsOnly))
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(stringResource(R.string.cs_typing_bubble), style = MaterialTheme.typography.bodyLarge)
                ChoicePills(options = listOf("pill" to R.string.typing_pill, "heart" to R.string.typing_heart), value = typingShape) { shape ->
                    ChatPrefs.setTypingShape(ctx, "group:" + gid, shape)
                    typingShape = shape
                }
            }
        }
        item { InfoRow(Icons.Rounded.Palette, stringResource(R.string.cs_theme) + ": " + stringResource(chatThemeOf(themeId).label)) { themeOpen = true } }
        if (isStaff) {
            item {
                InfoRow(
                    Icons.Rounded.Refresh,
                    stringResource(R.string.cs_disappear) + ": " + (if (disappear <= 0L) stringResource(R.string.cs_off) else durationLabel(ctx, disappear)),
                ) { disappearOpen = true }
            }
        }
        if (isStaff) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.group_allow_posts), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Switch(checked = allowPosts, onCheckedChange = { on ->
                        allowPosts = on
                        act("/candy/group/allow", JSONObject().put("kind", "posts").put("on", on))
                    })
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.group_allow_loops), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Switch(checked = allowLoops, onCheckedChange = { on ->
                        allowLoops = on
                        act("/candy/group/allow", JSONObject().put("kind", "loops").put("on", on))
                    })
                }
            }
        }
        if (canStats) item { InfoRow(Icons.Rounded.Insights, stringResource(R.string.group_activity)) { statsOpen = true } }
        if (isStaff && (approval || pending > 0)) {
            item {
                InfoRow(
                    Icons.Rounded.Person,
                    stringResource(R.string.group_requests) + (if (pending > 0) " (" + pending + ")" else ""),
                ) { requestsOpen = true }
            }
        }
        if (isStaff) item { InfoRow(Icons.Rounded.Block, stringResource(R.string.group_bans)) { bansOpen = true } }
        if (canInvite && inviteCode != null) item { InfoRow(Icons.Rounded.Link, stringResource(R.string.group_invite)) { inviteOpen = true } }
        if (isStaff) item { InfoRow(Icons.Rounded.Diamond, stringResource(R.string.group_ranks)) { ranksOpen = true } }
        item { InfoRow(Icons.Rounded.Delete, stringResource(R.string.group_clear)) { confirmClear = true } }

        if (myRole == "owner") {
            item {
                Text(
                    stringResource(R.string.group_perms_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 2.dp),
                )
            }
            for ((key, label) in GROUP_PERMS) {
                item(key = "perm_" + key) {
                    PermRow(stringResource(label), perms[key] ?: "admins") { mode ->
                        perms = perms + (key to mode)
                        act("/candy/group/perm", JSONObject().put("key", key).put("mode", mode))
                    }
                }
            }
        }

        item {
            Text(
                stringResource(R.string.group_members_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp),
            )
        }
        if (canManage) {
            item {
                Row(
                    Modifier.fillMaxWidth().clickable { adding = true }.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                    }
                    Text(stringResource(R.string.group_add_members), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
        items(members, key = { it.hash }) { m ->
            // what I may do to this member. The owner can never be touched; admins can handle each other
            val canRole = isStaff && !m.you && m.role != "owner"
            val canRank = isStaff && (m.role != "owner" || myRole == "owner")
            val canKick = !m.you && m.role != "owner" && (isStaff || (m.role == "member" && canManage))
            val canMute = isStaff && !m.you && m.role != "owner"
            val canOwner = myRole == "owner" && !m.you && m.role != "owner"
            Box {
                Row(
                    Modifier.fillMaxWidth().clickable { onOpenProfile(m.hash) }.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Avatar(m.hash, net.token, 48.dp)
                    Column(Modifier.weight(1f)) {
                        if (m.realName.isNotBlank()) Muted(m.realName)
                        NameWithBadge(
                            if (m.you) m.name.ifBlank { m.hash } + " (" + stringResource(R.string.group_you) + ")" else m.name.ifBlank { m.hash },
                            m.verified, MaterialTheme.typography.titleMedium, FontWeight.Bold, m.badge,
                        )
                        if (m.role != "member" || m.rankName.isNotBlank() || m.timeout > System.currentTimeMillis()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (m.role != "member") {
                                    Text(
                                        stringResource(if (m.role == "owner") R.string.group_role_owner else R.string.group_role_admin),
                                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                if (m.rankName.isNotBlank()) RankChip(m.rankName, m.rankColor)
                                if (m.timeout > System.currentTimeMillis()) {
                                    Text(stringResource(R.string.group_timed_out_short), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                    if (!m.you || canRank) {
                        AppIconButton(Icons.Rounded.MoreVert, null, { menuFor = m.hash })
                    }
                }
                DropdownMenu(expanded = menuFor == m.hash, onDismissRequest = { menuFor = null }) {
                    if (!m.you) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.cs_nick)) },
                            onClick = { menuFor = null; nickDraft = if (m.realName.isNotBlank()) m.name else ""; nickFor = m },
                        )
                    }
                    if (canRole) {
                        DropdownMenuItem(
                            text = { Text(stringResource(if (m.role == "admin") R.string.group_remove_admin else R.string.group_make_admin)) },
                            onClick = {
                                menuFor = null
                                act("/candy/group/role", JSONObject().put("hash", bareHash(m.hash)).put("role", if (m.role == "admin") "member" else "admin"))
                            },
                        )
                    }
                    if (canRank) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.group_rank_set)) },
                            onClick = { menuFor = null; rankFor = m },
                        )
                    }
                    if (canMute) {
                        DropdownMenuItem(
                            text = { Text(stringResource(if (m.timeout > System.currentTimeMillis()) R.string.group_unmute_member else R.string.group_mute_member)) },
                            onClick = {
                                menuFor = null
                                if (m.timeout > System.currentTimeMillis()) {
                                    act("/candy/group/timeout", JSONObject().put("hash", bareHash(m.hash)).put("until", 0))
                                } else {
                                    timeoutFor = m
                                }
                            },
                        )
                    }
                    if (canOwner) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.group_make_owner)) },
                            onClick = { menuFor = null; transferFor = m },
                        )
                    }
                    if (canKick) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.group_remove_member), color = MaterialTheme.colorScheme.error) },
                            onClick = { menuFor = null; banToo = false; confirmRemove = m },
                        )
                    }
                }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp).clickable { confirmLeave = true }.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text(stringResource(R.string.group_leave), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (themeOpen) {
        AlertDialog(
            onDismissRequest = { themeOpen = false },
            title = { Text(stringResource(R.string.cs_theme)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Muted(stringResource(R.string.group_theme_note))
                    for (th in ChatThemes) {
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                themeOpen = false
                                themeId = th.id
                                act("/candy/group/settings", JSONObject().put("theme", th.id))
                            }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ThemePreview(th, th.id == themeId, Modifier.width(104.dp).height(72.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(stringResource(th.label), Modifier.weight(1f))
                            if (th.id == themeId) Text("✓", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { themeOpen = false }) { Text(stringResource(R.string.close)) } },
        )
    }
    if (disappearOpen) {
        AlertDialog(
            onDismissRequest = { disappearOpen = false },
            title = { Text(stringResource(R.string.cs_disappear)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (ms in listOf(0L) + DisappearPresets) {
                        Row(
                            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable {
                                disappearOpen = false
                                disappear = ms
                                act("/candy/group/disappear", JSONObject().put("ms", ms))
                            }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(if (ms <= 0L) stringResource(R.string.cs_off) else durationLabel(ctx, ms), Modifier.weight(1f))
                            if (ms == disappear) Text("✓", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { disappearOpen = false }) { Text(stringResource(R.string.close)) } },
        )
    }
    val naming = nickFor
    if (naming != null) {
        AlertDialog(
            onDismissRequest = { nickFor = null },
            title = { Text(stringResource(R.string.cs_nick)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field(stringResource(R.string.cs_nick_label), nickDraft, { nickDraft = it.take(30) })
                    Muted(stringResource(R.string.cs_nick_hint))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    nickFor = null
                    act("/candy/group/nick", JSONObject().put("hash", bareHash(naming.hash)).put("nick", nickDraft.trim()))
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { nickFor = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    val muting = timeoutFor
    if (muting != null) {
        AlertDialog(
            onDismissRequest = { timeoutFor = null },
            title = { Text(stringResource(R.string.group_timeout_title, muting.name.ifBlank { muting.hash })) },
            text = {
                Column {
                    for ((label, ms) in listOf(R.string.group_dur_10m to 600_000L, R.string.group_dur_1h to 3_600_000L, R.string.group_dur_1d to 86_400_000L, R.string.group_dur_1w to 604_800_000L)) {
                        TextButton(onClick = {
                            timeoutFor = null
                            act("/candy/group/timeout", JSONObject().put("hash", bareHash(muting.hash)).put("until", System.currentTimeMillis() + ms))
                        }) { Text(stringResource(label)) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { timeoutFor = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    val handing = transferFor
    if (handing != null) {
        AlertDialog(
            onDismissRequest = { transferFor = null },
            title = { Text(stringResource(R.string.group_transfer_title)) },
            text = { Text(stringResource(R.string.group_transfer_confirm, handing.name.ifBlank { handing.hash })) },
            confirmButton = {
                TextButton(onClick = { transferFor = null; act("/candy/group/transfer", JSONObject().put("hash", bareHash(handing.hash))) }) {
                    Text(stringResource(R.string.group_make_owner), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { transferFor = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (editing) {
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(stringResource(R.string.group_edit)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field(stringResource(R.string.group_name_hint), editName, { editName = it.take(40) })
                    Field(stringResource(R.string.group_desc_hint), editDesc, { editDesc = it.take(500) })
                }
            },
            confirmButton = {
                TextButton(
                    enabled = editName.isNotBlank(),
                    onClick = {
                        editing = false
                        scope.launch {
                            error = ""
                            if (editName.trim() != name) {
                                val r = net.post("/candy/group/rename", JSONObject().put("gid", gid).put("name", editName.trim()))
                                if (!r.ok) error = r.message(ctx)
                            }
                            if (editDesc.trim() != desc) {
                                val r = net.post("/candy/group/desc", JSONObject().put("gid", gid).put("desc", editDesc.trim()))
                                if (!r.ok) error = r.message(ctx)
                            }
                            load()
                        }
                    },
                ) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (inviteOpen) {
        val link = "https://" + SHARE_HOST + "/?g=" + (inviteCode ?: "")
        AlertDialog(
            onDismissRequest = { inviteOpen = false },
            title = { Text(stringResource(R.string.group_invite)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                        Text(link, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                    }
                    if (isStaff) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.group_invite_approval), modifier = Modifier.weight(1f))
                            Switch(checked = approval, onCheckedChange = { on ->
                                approval = on
                                act("/candy/group/invite/approval", JSONObject().put("on", on))
                            })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.group_invite_on), modifier = Modifier.weight(1f))
                            Switch(checked = inviteOn, onCheckedChange = { on ->
                                inviteOn = on
                                act("/candy/group/invite/toggle", JSONObject().put("on", on))
                            })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = {
                            clipboard.setText(AnnotatedString(link))
                            Toast.makeText(ctx, R.string.group_invite_copied, Toast.LENGTH_SHORT).show()
                        }) { Text(stringResource(R.string.group_invite_copy)) }
                        TextButton(onClick = {
                            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, link)
                            ctx.startActivity(Intent.createChooser(send, null))
                        }) { Text(stringResource(R.string.group_invite_share)) }
                    }
                    if (isStaff) {
                        TextButton(onClick = { act("/candy/group/invite/reset", JSONObject()) }) {
                            Text(stringResource(R.string.group_invite_reset), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { inviteOpen = false }) { Text(stringResource(R.string.group_close)) } },
        )
    }
    val pickingRank = rankFor
    if (pickingRank != null) {
        AlertDialog(
            onDismissRequest = { rankFor = null },
            title = { Text(stringResource(R.string.group_rank_set)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (ranks.isEmpty()) Muted(stringResource(R.string.group_rank_empty))
                    for (rk in ranks) {
                        Box(Modifier.clip(CircleShape).clickable {
                            rankFor = null
                            act("/candy/group/rank/assign", JSONObject().put("hash", bareHash(pickingRank.hash)).put("rank", rk.id))
                        }) { TagPill(rk.name, rk.color) }
                    }
                    TextButton(onClick = {
                        rankFor = null
                        act("/candy/group/rank/assign", JSONObject().put("hash", bareHash(pickingRank.hash)).put("rank", ""))
                    }) { Text(stringResource(R.string.group_rank_none)) }
                }
            },
            confirmButton = { TextButton(onClick = { rankFor = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    val removing = confirmRemove
    if (removing != null) {
        AlertDialog(
            onDismissRequest = { confirmRemove = null },
            title = { Text(stringResource(R.string.group_remove_member)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.group_remove_confirm, removing.name.ifBlank { removing.hash }))
                    if (isStaff) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.group_ban_too), modifier = Modifier.weight(1f))
                            Switch(checked = banToo, onCheckedChange = { banToo = it })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemove = null
                    act("/candy/group/remove", JSONObject().put("hash", bareHash(removing.hash)).put("ban", banToo && isStaff))
                }) {
                    Text(stringResource(R.string.group_remove_member), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmRemove = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.group_clear)) },
            text = { Text(stringResource(R.string.group_clear_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    act("/candy/group/clear", JSONObject(), then = { Toast.makeText(ctx, R.string.group_clear_done, Toast.LENGTH_SHORT).show() })
                }) { Text(stringResource(R.string.group_clear), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text(stringResource(R.string.group_leave)) },
            text = { Text(stringResource(R.string.group_leave_confirm, name)) },
            confirmButton = {
                TextButton(onClick = { confirmLeave = false; act("/candy/group/leave", JSONObject(), then = { onLeft() }) }) {
                    Text(stringResource(R.string.group_leave), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

// ───────────────────────── the message counter ─────────────────────────

private class GStat(
    val name: String,
    val hash: String,
    val verified: Boolean,
    val badge: Badge?,
    val count: Int,
    val you: Boolean,
    val rankName: String,
    val rankColor: Int?,
)

/** Who writes the most: the members in order, for the last day, the last week, or since the start. */
@Composable
private fun GroupStatsScreen(net: Net, gid: String, onBack: () -> Unit, onOpenProfile: (String) -> Unit) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    var range by remember { mutableStateOf("day") }
    var rows by remember { mutableStateOf<List<GStat>>(emptyList()) }
    var total by remember { mutableStateOf(0) }
    var loaded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(range) {
        loaded = false
        error = ""
        val r = net.get("/candy/group/stats?gid=" + Uri.encode(gid) + "&range=" + range)
        if (r.ok) {
            total = r.body?.optInt("total") ?: 0
            val arr = r.body?.optJSONArray("rows")
            val list = ArrayList<GStat>()
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val rank = o.optJSONObject("rank")
                    list.add(
                        GStat(
                            name = o.optString("name"), hash = o.optString("hash"), verified = o.optBoolean("verified"),
                            badge = o.optJSONObject("badge").toBadge(), count = o.optInt("count"), you = o.optBoolean("you"),
                            rankName = rank?.optString("name").orEmpty(),
                            rankColor = if (rank == null || rank.isNull("color")) null else rank.optInt("color"),
                        ),
                    )
                }
            }
            rows = list
        } else {
            error = r.message(ctx)
        }
        loaded = true
    }

    val top = rows.firstOrNull()?.count ?: 0
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
            Text(
                stringResource(R.string.group_activity), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((key, label) in listOf("day" to R.string.group_activity_day, "week" to R.string.group_activity_week, "all" to R.string.group_activity_all)) {
                val on = range == key
                Surface(
                    shape = CircleShape,
                    color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.clip(CircleShape).clickable { if (!on) range = key },
                ) {
                    Text(
                        stringResource(label),
                        color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    )
                }
            }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            ErrorText(error)
            if (loaded) Muted(stringResource(R.string.group_activity_total, total))
        }
        LazyColumn(contentPadding = PaddingValues(bottom = LocalBarInset.current + 16.dp), modifier = Modifier.fillMaxSize()) {
            itemsIndexed(rows, key = { _, s -> s.hash }) { i, s ->
                Row(
                    Modifier.fillMaxWidth().clickable { onOpenProfile(s.hash) }.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        (i + 1).toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        color = if (i < 3 && s.count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(26.dp),
                    )
                    Avatar(s.hash, net.token, 44.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.weight(1f, fill = false)) {
                                NameWithBadge(s.name.ifBlank { s.hash }, s.verified, MaterialTheme.typography.titleSmall, FontWeight.Bold, s.badge)
                            }
                            if (s.rankName.isNotBlank()) RankChip(s.rankName, s.rankColor)
                        }
                        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))) {
                            if (top > 0 && s.count > 0) {
                                Box(Modifier.fillMaxWidth(s.count.toFloat() / top).fillMaxHeight().background(MaterialTheme.colorScheme.primary))
                            }
                        }
                    }
                    Text(s.count.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            if (loaded && rows.isEmpty()) {
                item { Muted(stringResource(R.string.group_activity_empty), Modifier.fillMaxWidth().padding(24.dp)) }
            }
        }
    }
}

// ───────────────────────── ranks ─────────────────────────

/** The ranks of a group: made, renamed, coloured and deleted here, handed to members from the members list. */
@Composable
private fun GroupRanksScreen(net: Net, gid: String, ranks: List<GRank>, onBack: () -> Unit, onChanged: () -> Unit) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<GRank?>(null) }
    var creating by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var color by remember { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf("") }

    fun save(id: String?) {
        val chosen = color
        scope.launch {
            error = ""
            val body = JSONObject().put("gid", gid).put("name", name.trim())
            if (id != null) body.put("id", id)
            if (chosen != null) body.put("color", chosen) else body.put("color", JSONObject.NULL)
            val r = net.post("/candy/group/rank/save", body)
            if (r.ok) {
                editing = null
                creating = false
                onChanged()
            } else {
                error = r.message(ctx)
            }
        }
    }
    fun delete(id: String) {
        scope.launch {
            val r = net.post("/candy/group/rank/delete", JSONObject().put("gid", gid).put("id", id))
            if (r.ok) {
                editing = null
                onChanged()
            } else {
                error = r.message(ctx)
            }
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
            Text(
                stringResource(R.string.group_ranks), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            ErrorText(error)
            Muted(stringResource(R.string.group_ranks_hint))
        }
        LazyColumn(contentPadding = PaddingValues(bottom = LocalBarInset.current + 16.dp), modifier = Modifier.fillMaxSize()) {
            item {
                Row(
                    Modifier.fillMaxWidth().clickable { name = ""; color = null; error = ""; creating = true }.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                    }
                    Text(stringResource(R.string.group_rank_new), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            items(ranks, key = { it.id }) { rk ->
                Row(
                    Modifier.fillMaxWidth().clickable { name = rk.name; color = rk.color; error = ""; editing = rk }.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TagPill(rk.name, rk.color)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    val current = editing
    if (creating || current != null) {
        AlertDialog(
            onDismissRequest = { creating = false; editing = null },
            title = { Text(stringResource(if (current != null) R.string.group_rank_edit else R.string.group_rank_new)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Field(stringResource(R.string.group_rank_name_hint), name, { name = it.take(14) })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in RANK_SWATCHES.take(5)) RankSwatch(c, color == c) { color = c }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in RANK_SWATCHES.drop(5)) RankSwatch(c, color == c) { color = c }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TagPill(name.ifBlank { "…" }, color)
                    }
                    ErrorText(error)
                    if (current != null) {
                        TextButton(onClick = { delete(current.id) }) {
                            Text(stringResource(R.string.group_rank_delete), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = { save(current?.id) }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { creating = false; editing = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun RankSwatch(rgb: Int, selected: Boolean, onClick: () -> Unit) {
    val c = Color(0xFF000000.toInt() or rgb)
    Box(
        Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(c)
            .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .clickable(onClick = onClick),
    )
}

// ───────────────────────── joining with a link ─────────────────────────

/** Opens from an invite link: shows the group, and a button to join (or to open it if you are in already). */
@Composable
fun JoinGroupScreen(net: Net, code: String, onBack: () -> Unit, onJoined: (String) -> Unit) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(true) }
    var invalid by remember { mutableStateOf(false) }
    var gid by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var count by remember { mutableStateOf(0) }
    var avatarV by remember { mutableStateOf(0) }
    var member by remember { mutableStateOf(false) }
    var approvalNeeded by remember { mutableStateOf(false) }
    var requested by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(code) {
        val r = net.get("/candy/group/invite/preview?code=" + Uri.encode(code))
        if (r.ok) {
            gid = r.body?.optString("id").orEmpty()
            name = r.body?.optString("name").orEmpty()
            desc = r.body?.optString("desc").orEmpty()
            count = r.body?.optInt("count") ?: 0
            avatarV = r.body?.optInt("avatarV") ?: 0
            member = r.body?.optBoolean("member") == true
            approvalNeeded = r.body?.optBoolean("approval") == true
        } else {
            invalid = true
        }
        loading = false
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            if (loading) {
                CircularProgressIndicator()
            } else if (invalid) {
                GroupAvatar(72.dp)
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.group_join_invalid), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            } else {
                GroupAvatar(112.dp, gid = gid, version = avatarV, token = net.token)
                Spacer(Modifier.height(16.dp))
                Text(name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
                Muted(stringResource(R.string.group_members_count, count))
                if (desc.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(24.dp))
                ErrorText(error)
                if (requested) Muted(stringResource(R.string.group_join_requested))
                if (!requested) Button(
                    enabled = !busy,
                    onClick = {
                        if (member) {
                            onJoined(gid)
                        } else {
                            scope.launch {
                                busy = true
                                error = ""
                                val r = net.post("/candy/group/join", JSONObject().put("code", code))
                                busy = false
                                val joined = r.body?.optString("id").orEmpty()
                                if (r.ok && r.body?.optBoolean("pending") == true) requested = true
                                else if (r.ok && joined.isNotEmpty()) onJoined(joined) else error = r.message(ctx)
                            }
                        }
                    },
                ) { Text(stringResource(if (member) R.string.group_join_open else if (approvalNeeded) R.string.group_join_request else R.string.group_join)) }
            }
        }
    }
}

// ───────────────────────── join requests and bans ─────────────────────────

private class GPerson(val name: String, val hash: String, val verified: Boolean, val badge: Badge?)

private fun JSONArray?.toPeople(): List<GPerson> {
    val out = ArrayList<GPerson>()
    if (this == null) return out
    for (i in 0 until length()) {
        val o = optJSONObject(i) ?: continue
        out.add(GPerson(o.optString("name"), o.optString("hash"), o.optBoolean("verified"), o.optJSONObject("badge").toBadge()))
    }
    return out
}

/** People who asked to join with the invite link: an admin lets them in, or turns them down. */
@Composable
private fun GroupRequestsScreen(net: Net, gid: String, onBack: () -> Unit, onOpenProfile: (String) -> Unit, onChanged: () -> Unit) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var people by remember { mutableStateOf<List<GPerson>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    suspend fun load() {
        val r = net.get("/candy/group/requests?gid=" + Uri.encode(gid))
        if (r.ok) people = r.body?.optJSONArray("rows").toPeople() else error = r.message(ctx)
        loaded = true
    }
    LaunchedEffect(gid) { load() }
    fun answer(path: String, p: GPerson) {
        scope.launch {
            error = ""
            val r = net.post(path, JSONObject().put("gid", gid).put("hash", bareHash(p.hash)))
            if (!r.ok) error = r.message(ctx)
            load()
            onChanged()
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
            Text(
                stringResource(R.string.group_requests), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
        Column(Modifier.padding(horizontal = 16.dp)) { ErrorText(error) }
        LazyColumn(contentPadding = PaddingValues(bottom = LocalBarInset.current + 16.dp), modifier = Modifier.fillMaxSize()) {
            items(people, key = { it.hash }) { p ->
                Row(
                    Modifier.fillMaxWidth().clickable { onOpenProfile(p.hash) }.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Avatar(p.hash, net.token, 48.dp)
                    Column(Modifier.weight(1f)) {
                        NameWithBadge(p.name.ifBlank { p.hash }, p.verified, MaterialTheme.typography.titleMedium, FontWeight.Bold, p.badge)
                    }
                    AppIconButton(Icons.Rounded.Check, stringResource(R.string.group_request_approve), { answer("/candy/group/request/approve", p) }, tint = MaterialTheme.colorScheme.primary)
                    AppIconButton(Icons.Rounded.Close, stringResource(R.string.group_request_reject), { answer("/candy/group/request/reject", p) })
                }
            }
            if (loaded && people.isEmpty()) {
                item { Muted(stringResource(R.string.group_requests_empty), Modifier.fillMaxWidth().padding(24.dp)) }
            }
        }
    }
}

/** People removed with a ban: they cannot come back by the link until an admin lifts the ban. */
@Composable
private fun GroupBansScreen(net: Net, gid: String, onBack: () -> Unit, onOpenProfile: (String) -> Unit) {
    BackHandler { onBack() }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var people by remember { mutableStateOf<List<GPerson>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    suspend fun load() {
        val r = net.get("/candy/group/bans?gid=" + Uri.encode(gid))
        if (r.ok) people = r.body?.optJSONArray("rows").toPeople() else error = r.message(ctx)
        loaded = true
    }
    LaunchedEffect(gid) { load() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
            Text(
                stringResource(R.string.group_bans), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
        Column(Modifier.padding(horizontal = 16.dp)) { ErrorText(error) }
        LazyColumn(contentPadding = PaddingValues(bottom = LocalBarInset.current + 16.dp), modifier = Modifier.fillMaxSize()) {
            items(people, key = { it.hash }) { p ->
                Row(
                    Modifier.fillMaxWidth().clickable { onOpenProfile(p.hash) }.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Avatar(p.hash, net.token, 48.dp)
                    Column(Modifier.weight(1f)) {
                        NameWithBadge(p.name.ifBlank { p.hash }, p.verified, MaterialTheme.typography.titleMedium, FontWeight.Bold, p.badge)
                    }
                    TextButton(onClick = {
                        scope.launch {
                            error = ""
                            val r = net.post("/candy/group/unban", JSONObject().put("gid", gid).put("hash", bareHash(p.hash)))
                            if (!r.ok) error = r.message(ctx)
                            load()
                        }
                    }) { Text(stringResource(R.string.group_unban)) }
                }
            }
            if (loaded && people.isEmpty()) {
                item { Muted(stringResource(R.string.group_bans_empty), Modifier.fillMaxWidth().padding(24.dp)) }
            }
        }
    }
}

// ───────────────────────── polls, forwarding, who has seen ─────────────────────────

private class GHit(val n: Int, val mine: Boolean, val text: String, val at: Long, val name: String)

/** A poll inside a message: the options with how many chose each, and a tap to vote (or to take the vote back). */
@Composable
private fun PollBlock(p: GPoll, textColor: Color, onVote: (List<Int>) -> Unit) {
    val base = maxOf(if (p.multi) p.voters else p.options.sumOf { it.second }, 1)
    Column(Modifier.widthIn(min = 220.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(p.q, color = textColor, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        Text(
            stringResource(if (p.multi) R.string.group_poll_multi else R.string.group_poll_single),
            color = textColor.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall,
        )
        for ((i, opt) in p.options.withIndex()) {
            val on = i in p.mine
            val frac = (opt.second.toFloat() / base).coerceIn(0f, 1f)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .drawBehind {
                        drawRect(textColor.copy(alpha = 0.10f))
                        drawRect(textColor.copy(alpha = 0.22f), size = Size(size.width * frac, size.height))
                    }
                    .clickable(enabled = !p.closed) {
                        val next = if (p.multi) (if (on) p.mine - i else p.mine + i) else (if (on) emptyList() else listOf(i))
                        onVote(next)
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(if (on) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, contentDescription = null, tint = textColor, modifier = Modifier.size(18.dp))
                Text(opt.first, color = textColor, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(opt.second.toString(), color = textColor, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
        Text(
            stringResource(R.string.group_poll_votes, p.voters) + (if (p.closed) " · " + stringResource(R.string.group_poll_closed) else ""),
            color = textColor.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun PollCreateDialog(onDismiss: () -> Unit, onCreate: (String, List<String>, Boolean) -> Unit) {
    var question by remember { mutableStateOf("") }
    val options = remember { mutableStateListOf("", "") }
    var multi by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.group_poll_new)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Field(stringResource(R.string.group_poll_question), question, { question = it.take(200) })
                for (i in options.indices) {
                    Field(stringResource(R.string.group_poll_option, i + 1), options[i], { options[i] = it.take(60) })
                }
                if (options.size < 10) {
                    TextButton(onClick = { options.add("") }) { Text(stringResource(R.string.group_poll_add_option)) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.group_poll_allow_multi), modifier = Modifier.weight(1f))
                    Switch(checked = multi, onCheckedChange = { multi = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = question.isNotBlank() && options.count { it.isNotBlank() } >= 2,
                onClick = { onCreate(question.trim(), options.map { it.trim() }.filter { it.isNotEmpty() }, multi) },
            ) { Text(stringResource(R.string.group_create)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/** Send a message's text on to one of my chats (a person or another group). */
@Composable
private fun GroupForwardDialog(net: Net, currentGid: String, text: String, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var people by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }    // name to hash
    var groups by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }    // name to id
    var typed by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val r = net.get("/candy/dm/inbox")
        if (r.ok) {
            val a = r.body?.optJSONArray("threads")
            val list = ArrayList<Pair<String, String>>()
            if (a != null) {
                for (i in 0 until minOf(a.length(), 6)) {
                    val peer = a.optJSONObject(i)?.optJSONObject("peer") ?: continue
                    list.add(peer.optString("name") to peer.optString("hash"))
                }
            }
            people = list
            val g = r.body?.optJSONArray("groups")
            val gl = ArrayList<Pair<String, String>>()
            if (g != null) {
                for (i in 0 until g.length()) {
                    val o = g.optJSONObject(i) ?: continue
                    if (o.optString("id") != currentGid) gl.add(o.optString("name") to o.optString("id"))
                }
            }
            groups = gl.take(6)
        }
    }

    fun post(path: String, body: JSONObject) {
        scope.launch {
            busy = true
            error = ""
            val r = net.post(path, body.put("text", text).put("fwd", true))
            busy = false
            if (r.ok) done = ctx.getString(R.string.loop_sent) else error = r.message(ctx)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.msg_forward_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for ((name, id) in groups) {
                    TextButton(onClick = { post("/candy/group/send", JSONObject().put("gid", id)) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                        Text("👥 " + name.ifBlank { id })
                    }
                }
                for ((name, hash) in people) {
                    TextButton(onClick = { post("/candy/dm/send", JSONObject().put("hash", bareHash(hash))) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                        Text(name.ifBlank { hash })
                    }
                }
                Field(stringResource(R.string.loop_send_hash), typed, { typed = it })
                if (done.isNotEmpty()) Text(done, color = MaterialTheme.colorScheme.primary)
                ErrorText(error)
            }
        },
        confirmButton = {
            TextButton(onClick = { post("/candy/dm/send", JSONObject().put("hash", bareHash(typed))) }, enabled = !busy && typed.isNotBlank()) {
                Text(stringResource(R.string.post_send))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
}

/** Who has read a message (only its writer and the admins see this, and people who hide their reads are left out). */
@Composable
private fun GroupSeenDialog(net: Net, gid: String, n: Int, onDismiss: () -> Unit) {
    var rows by remember { mutableStateOf<List<GPerson>>(emptyList()) }
    var total by remember { mutableStateOf(0) }
    var loaded by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    var error by remember { mutableStateOf("") }
    LaunchedEffect(n) {
        val r = net.get("/candy/group/seen?gid=" + Uri.encode(gid) + "&n=" + n)
        if (r.ok) {
            rows = r.body?.optJSONArray("rows").toPeople()
            total = r.body?.optInt("total") ?: 0
        } else {
            error = r.message(ctx)
        }
        loaded = true
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.group_seen_title, rows.size, total)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ErrorText(error)
                if (loaded && rows.isEmpty() && error.isEmpty()) Muted(stringResource(R.string.group_seen_none))
                for (p in rows) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Avatar(p.hash, net.token, 36.dp)
                        NameWithBadge(p.name.ifBlank { p.hash }, p.verified, MaterialTheme.typography.titleSmall, FontWeight.Bold, p.badge)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
}
