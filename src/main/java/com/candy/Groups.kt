package com.candy

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.text.format.DateUtils
import android.util.Base64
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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

/** The line in the middle of a group chat ("A added B"), also used for the preview in the chats list. */
internal fun groupSysText(ctx: Context, sys: String, value: String, mine: Boolean, actor: String, target: String): String {
    val a = if (mine) ctx.getString(R.string.group_you) else actor.ifBlank { "?" }
    val t = target.ifBlank { "?" }
    return when (sys) {
        "create" -> ctx.getString(R.string.group_sys_create, a, value)
        "add" -> ctx.getString(R.string.group_sys_add, a, t)
        "remove" -> ctx.getString(R.string.group_sys_remove, a, t)
        "leave" -> ctx.getString(R.string.group_sys_leave, a)
        "rename" -> ctx.getString(R.string.group_sys_rename, a, value)
        "role" -> when (value) {
            "admin" -> ctx.getString(R.string.group_sys_role_admin, a, t)
            "owner" -> ctx.getString(R.string.group_sys_role_owner, t)
            else -> ctx.getString(R.string.group_sys_role_member, a, t)
        }
        "manage" -> ctx.getString(if (value == "all") R.string.group_sys_manage_all else R.string.group_sys_manage_admins, a)
        else -> ""
    }
}

/** The round picture of a group: no photo yet, so the people icon. */
@Composable
fun GroupAvatar(size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.Group, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(size * 0.5f))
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
)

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
    )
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
        val quoted = replyTo
        scope.launch {
            busy = true
            error = ""
            val body = JSONObject().put("gid", gid).put("text", text)
            if (quoted != null) body.put("reply", quoted.n)
            val r = net.post("/candy/group/send", body)
            busy = false
            if (r.ok) {
                addSent(r.body)
                input = ""
                replyTo = null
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
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
            Row(
                Modifier.weight(1f).clip(MaterialTheme.shapes.medium).clickable(onClick = onOpenInfo).padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GroupAvatar(40.dp)
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        if (typingNames.isNotEmpty()) stringResource(R.string.group_typing, typingNames.joinToString(", ")) else stringResource(R.string.group_members_count, count),
                        style = MaterialTheme.typography.bodySmall, color = busyColor, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(CandyBrand.hairline()))

        LazyColumn(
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
                if (m.sys != null) {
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
                    val bubbleColor = if (m.mine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                    val textColor = if (m.mine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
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
                                Text(
                                    m.senderName.ifBlank { m.senderHash }, style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 10.dp, bottom = 2.dp),
                                )
                            }
                            Surface(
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
                                        if (m.replyN > 0) {
                                            val snippet = when (m.replyKind) {
                                                "voice" -> "🎤 " + stringResource(R.string.chat_kind_voice)
                                                "image" -> "📷 " + stringResource(R.string.chat_kind_image)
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
                                        if (m.text.isNotEmpty()) Text(m.text, color = textColor, style = MaterialTheme.typography.bodyLarge)
                                    }
                                    Text(
                                        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(m.at)),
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
        }

        // ───── what I write ─────
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ErrorText(error)
            val quoted = replyTo
            if (quoted != null) {
                val quotedText = when {
                    quoted.voiceMs != null -> stringResource(R.string.chat_kind_voice)
                    quoted.hasImage && quoted.text.isEmpty() -> stringResource(R.string.chat_kind_image)
                    else -> quoted.text.take(80)
                }
                ComposerNote(
                    Icons.AutoMirrored.Rounded.Reply,
                    stringResource(R.string.chat_replying, if (quoted.mine) stringResource(R.string.nav_me) else quoted.senderName.ifBlank { quoted.senderHash }),
                    quotedText,
                ) { replyTo = null }
            }
            if (recording) {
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
                    val barColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    val onBar = MaterialTheme.colorScheme.onSurface
                    val onBarMuted = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                    val accent = MaterialTheme.colorScheme.primary
                    val onAccent = MaterialTheme.colorScheme.onPrimary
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
                            AppIconButton(Icons.Rounded.Image, null, { pickImage.launch("image/*") }, tint = onBarMuted)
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
                    if (sel.text.isNotBlank()) {
                        GroupAction(Icons.Rounded.ContentCopy, stringResource(R.string.msg_action_copy)) { clipboard.setText(AnnotatedString(sel.text)); selected = null }
                    }
                    if (!sel.mine) {
                        GroupAction(Icons.Rounded.Person, stringResource(R.string.group_view_profile)) { selected = null; onOpenProfile(sel.senderHash) }
                    }
                    if (sel.mine || myRole != "member") {
                        GroupAction(Icons.Rounded.Delete, stringResource(R.string.msg_action_delete), danger = true) { deleting = sel; selected = null }
                    }
                }
            },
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

private class GMember(val name: String, val hash: String, val verified: Boolean, val badge: Badge?, val role: String, val you: Boolean)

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
    var name by remember { mutableStateOf("") }
    var myRole by remember { mutableStateOf("member") }
    var canManage by remember { mutableStateOf(false) }
    var manage by remember { mutableStateOf("admins") }
    var count by remember { mutableStateOf(0) }
    var max by remember { mutableStateOf(50) }
    var muted by remember { mutableStateOf(false) }
    var members by remember { mutableStateOf<List<GMember>>(emptyList()) }
    var error by remember { mutableStateOf("") }
    var adding by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf("") }
    var confirmLeave by remember { mutableStateOf(false) }
    var menuFor by remember { mutableStateOf<String?>(null) }
    var confirmRemove by remember { mutableStateOf<GMember?>(null) }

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
            myRole = g.optString("myRole", "member")
            canManage = g.optBoolean("canManage")
            manage = g.optString("manage", "admins")
            count = g.optInt("count")
            max = g.optInt("max", 50)
        }
        muted = r.body?.optBoolean("mute") == true
        val arr = r.body?.optJSONArray("members")
        val list = ArrayList<GMember>()
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                list.add(
                    GMember(
                        name = o.optString("name"), hash = o.optString("hash"), verified = o.optBoolean("verified"),
                        badge = o.optJSONObject("badge").toBadge(), role = o.optString("role", "member"), you = o.optBoolean("you"),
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

    if (adding) {
        AddMembersScreen(
            net = net, gid = gid, exclude = members.map { bareHash(it.hash) }.toSet(),
            onBack = { adding = false },
            onDone = { adding = false; scope.launch { load() } },
        )
        return
    }

    fun canRemove(m: GMember): Boolean = !m.you && m.role != "owner" && (myRole == "owner" || (m.role == "member" && canManage))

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
                GroupAvatar(96.dp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 24.dp), textAlign = TextAlign.Center)
                    if (myRole == "owner" || myRole == "admin") {
                        AppIconButton(Icons.Rounded.Edit, stringResource(R.string.group_rename), { renameText = name; renaming = true })
                    }
                }
                Muted(stringResource(R.string.group_members_count, count))
            }
        }
        item { Column(Modifier.padding(horizontal = 16.dp)) { ErrorText(error) } }
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(if (muted) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications, contentDescription = null)
                Text(stringResource(R.string.group_mute), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Switch(checked = muted, onCheckedChange = { on ->
                    muted = on
                    act("/candy/group/settings", JSONObject().put("mute", on))
                })
            }
        }
        if (myRole == "owner") {
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Text(stringResource(R.string.group_manage_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    for ((mode, label) in listOf("admins" to R.string.group_manage_admins, "all" to R.string.group_manage_all)) {
                        Row(
                            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable {
                                if (manage != mode) {
                                    manage = mode
                                    act("/candy/group/manage", JSONObject().put("mode", mode))
                                }
                            },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = manage == mode, onClick = null)
                            Text(stringResource(label), modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 10.dp))
                        }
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
                    Modifier.fillMaxWidth().clickable(enabled = count < max) { adding = true }.padding(horizontal = 20.dp, vertical = 10.dp),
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
            Box {
                Row(
                    Modifier.fillMaxWidth().clickable { onOpenProfile(m.hash) }.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Avatar(m.hash, net.token, 48.dp)
                    Column(Modifier.weight(1f)) {
                        NameWithBadge(
                            if (m.you) m.name.ifBlank { m.hash } + " (" + stringResource(R.string.group_you) + ")" else m.name.ifBlank { m.hash },
                            m.verified, MaterialTheme.typography.titleMedium, FontWeight.Bold, m.badge,
                        )
                        if (m.role != "member") {
                            Text(
                                stringResource(if (m.role == "owner") R.string.group_role_owner else R.string.group_role_admin),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    val canPromote = myRole == "owner" && !m.you && m.role != "owner"
                    if (canPromote || canRemove(m)) {
                        AppIconButton(Icons.Rounded.MoreVert, null, { menuFor = m.hash })
                    }
                }
                DropdownMenu(expanded = menuFor == m.hash, onDismissRequest = { menuFor = null }) {
                    if (myRole == "owner" && !m.you && m.role != "owner") {
                        DropdownMenuItem(
                            text = { Text(stringResource(if (m.role == "admin") R.string.group_remove_admin else R.string.group_make_admin)) },
                            onClick = {
                                menuFor = null
                                act("/candy/group/role", JSONObject().put("hash", bareHash(m.hash)).put("role", if (m.role == "admin") "member" else "admin"))
                            },
                        )
                    }
                    if (canRemove(m)) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.group_remove_member), color = MaterialTheme.colorScheme.error) },
                            onClick = { menuFor = null; confirmRemove = m },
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

    if (renaming) {
        AlertDialog(
            onDismissRequest = { renaming = false },
            title = { Text(stringResource(R.string.group_rename)) },
            text = { Field(stringResource(R.string.group_name_hint), renameText, { renameText = it.take(40) }) },
            confirmButton = {
                TextButton(
                    enabled = renameText.isNotBlank(),
                    onClick = { renaming = false; act("/candy/group/rename", JSONObject().put("name", renameText.trim())) },
                ) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { renaming = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    val removing = confirmRemove
    if (removing != null) {
        AlertDialog(
            onDismissRequest = { confirmRemove = null },
            title = { Text(stringResource(R.string.group_remove_member)) },
            text = { Text(stringResource(R.string.group_remove_confirm, removing.name.ifBlank { removing.hash })) },
            confirmButton = {
                TextButton(onClick = { confirmRemove = null; act("/candy/group/remove", JSONObject().put("hash", bareHash(removing.hash))) }) {
                    Text(stringResource(R.string.group_remove_member), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmRemove = null }) { Text(stringResource(R.string.cancel)) } },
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
