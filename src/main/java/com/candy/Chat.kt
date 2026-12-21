package com.candy

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.vector.ImageVector
import android.text.format.DateUtils
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.ui.graphics.lerp
import java.text.DateFormat
import java.util.Date
import java.util.TimeZone
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.Manifest
import android.content.pm.PackageManager
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.runtime.DisposableEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Checklist
import androidx.activity.compose.BackHandler
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.IntOffset
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.Spacer
import android.net.Uri
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.json.JSONObject

private class ChatThread(
    val name: String,
    val hash: String,
    val lastText: String,
    val lastKind: String,
    val lastDeleted: Boolean,
    val nick: String,
    val lastSeen: Boolean,
    val unread: Int,
    val verified: Boolean = false,
    val badge: Badge? = null,
    val muted: Boolean = false,
    val group: Boolean = false,      // a group chat: its hash is "@group:<id>"
    val avatarV: Int = 0,            // the version of the photo of a group (0 = none)
    val at: Long = 0L,               // time of the last message, to order private chats and groups together
)

private data class ChatMsg(
    val n: Int,
    val mine: Boolean,
    val text: String,
    val loopId: String?,
    val loopOwnerHash: String,
    val loopOwnerName: String,
    val loopGone: Boolean,
    val stickerId: String?,
    val replyN: Int,
    val replyText: String,
    val replyMine: Boolean,
    val replyKind: String,
    val trackId: String?,
    val trackOwnerHash: String,
    val trackOwnerName: String,
    val trackCaption: String,
    val trackHasImage: Boolean,
    val trackGone: Boolean,
    val at: Long,
    val edited: Boolean,
    val deleted: Boolean,
    val myReaction: String?,
    val theirReaction: String?,
    val forwarded: Boolean,
    val hidden: Boolean,
    val sys: String?,
    val sysValue: String,
    val voiceMs: Long?,
    val hasImage: Boolean = false,
    val imageW: Int = 0,
    val imageH: Int = 0,
    val driftText: String = "",
)

/** A pinned message: which one, until when, and whether I pinned it. */
private class PinInfo(val n: Int, val until: Long, val mine: Boolean, val msg: ChatMsg)

private const val EDIT_WINDOW_MS = 15 * 60 * 1000L

/** One result of searching inside a chat. */
private class SearchHit(val n: Int, val mine: Boolean, val text: String, val at: Long)
internal val QUICK_REACTIONS = listOf("❤️", "😂", "😮", "😢", "👍", "🔥")
private val MORE_REACTIONS = listOf(
    "❤️", "😂", "😮", "😢", "👍", "🔥", "😍", "🥰", "😘", "😎", "🤔", "😅",
    "🙏", "👏", "🎉", "💯", "😭", "😡", "🤣", "😴", "👎", "💔", "✨", "🙌",
    "😇", "🤝", "💪", "👀", "🫶", "😬",
)

private fun msgPreview(m: ChatMsg): String = when {
    m.stickerId != null -> "😊"
    m.voiceMs != null -> "🎤"
    m.hasImage -> "📷" + (if (m.text.isNotEmpty()) " " + m.text else "")
    m.text.isNotEmpty() -> m.text
    m.trackId != null -> "🖼️"
    m.loopId != null -> "🎬"
    else -> ""
}

private fun canEdit(m: ChatMsg): Boolean =
    m.mine && !m.deleted && m.stickerId == null && !m.hasImage && m.text.isNotEmpty() && System.currentTimeMillis() - m.at <= EDIT_WINDOW_MS

private fun JSONObject.nullableString(key: String): String? = if (isNull(key)) null else optString(key).ifEmpty { null }

private fun JSONObject.toChatMsg(): ChatMsg {
    val loop = optJSONObject("loop")
    val owner = loop?.optJSONObject("owner")
    val reply = optJSONObject("reply")
    val track = optJSONObject("track")
    val trackOwner = track?.optJSONObject("owner")
    return ChatMsg(
        n = optInt("n"),
        mine = optBoolean("mine"),
        text = optString("text"),
        loopId = loop?.optString("id")?.takeIf { it.isNotEmpty() },
        loopOwnerHash = owner?.optString("hash").orEmpty(),
        loopOwnerName = owner?.optString("name").orEmpty(),
        loopGone = loop?.optBoolean("gone") == true,
        stickerId = optJSONObject("sticker")?.optString("id")?.takeIf { it.isNotEmpty() },
        replyN = reply?.optInt("n") ?: 0,
        replyText = reply?.optString("text").orEmpty(),
        replyMine = reply?.optBoolean("mine") == true,
        replyKind = reply?.optString("kind").orEmpty(),
        trackId = track?.optString("id")?.takeIf { it.isNotEmpty() },
        trackOwnerHash = trackOwner?.optString("hash").orEmpty(),
        trackOwnerName = trackOwner?.optString("name").orEmpty(),
        trackCaption = track?.optString("caption").orEmpty(),
        trackHasImage = track?.optBoolean("hasImage") == true,
        trackGone = track?.optBoolean("gone") == true,
        at = optLong("at"),
        edited = !isNull("edited") && optLong("edited") > 0L,
        deleted = optBoolean("deleted"),
        myReaction = optJSONObject("reactions")?.nullableString("mine"),
        theirReaction = optJSONObject("reactions")?.nullableString("theirs"),
        forwarded = optBoolean("forwarded"),
        hidden = optBoolean("hidden"),
        sys = nullableString("sys"),
        sysValue = optString("value"),
        voiceMs = optJSONObject("voice")?.optLong("ms"),
        hasImage = optJSONObject("image") != null,
        imageW = optJSONObject("image")?.optInt("w") ?: 0,
        imageH = optJSONObject("image")?.optInt("h") ?: 0,
        driftText = optJSONObject("drift")?.let { dr -> dr.optString("text").ifBlank { "🖼" } }.orEmpty(),
    )
}

private fun hoursLeft(ms: Long): Int = maxOf(1L, (ms + 3_599_999L) / 3_600_000L).toInt()

/**
 * The Chats tab: a header (select chats, my name, Candy, new message), a search box, the drifts strip,
 * a thin line, then the conversations. A Flare streak sits next to the "seen" eye of its chat.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatsScreen(
    net: Net,
    refreshKey: Int,
    onOpenChat: (String) -> Unit,
    onOpenFlare: (String) -> Unit,
    onSendFlare: (String) -> Unit,
    onOpenAi: () -> Unit = {},
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var threads by remember { mutableStateOf<List<ChatThread>>(emptyList()) }
    var flows by remember { mutableStateOf<List<FlowInfo>>(emptyList()) }
    var flareFriends by remember { mutableStateOf<List<FlareFriend>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var composingDrift by remember { mutableStateOf(false) }
    var myDrifts by remember { mutableStateOf<List<Drift>>(emptyList()) }     // my drifts that are still alive
    var editingDrift by remember { mutableStateOf<Drift?>(null) }
    var otherDrifts by remember { mutableStateOf<List<Drift>>(emptyList()) }  // drifts of the people I follow
    var viewingDrift by remember { mutableStateOf<Drift?>(null) }
    var myHash by remember { mutableStateOf("") }
    var myName by remember { mutableStateOf("") }
    var driftSlots by remember { mutableStateOf(1) }                         // 2 with Plus
    var query by remember { mutableStateOf("") }
    var selecting by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var menuFor by remember { mutableStateOf<String?>(null) }                // long-press menu of one chat
    var muteTargets by remember { mutableStateOf<Set<String>?>(null) }
    var deleteTargets by remember { mutableStateOf<Set<String>?>(null) }
    var leaveGroup by remember { mutableStateOf<ChatThread?>(null) }   // a group I am asked to leave from the list
    var newMessage by remember { mutableStateOf(false) }
    var newGroup by remember { mutableStateOf(false) }
    var tick by remember { mutableStateOf(0) }

    fun parseThreads(arr: org.json.JSONArray?, groups: org.json.JSONArray? = null): List<ChatThread> {
        val out = ArrayList<ChatThread>()
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val peer = o.optJSONObject("peer")
                out.add(
                    ChatThread(
                        name = peer?.optString("name").orEmpty(),
                        hash = peer?.optString("hash").orEmpty(),
                        lastText = o.optJSONObject("last")?.optString("text").orEmpty(),
                        lastKind = o.optJSONObject("last")?.optString("kind").orEmpty(),
                        lastDeleted = o.optJSONObject("last")?.optBoolean("deleted") == true,
                        nick = o.optString("nick"),
                        lastSeen = o.optJSONObject("last")?.optBoolean("seen") == true,
                        unread = o.optInt("unread"),
                        verified = peer?.optBoolean("verified") == true,
                        badge = peer?.optJSONObject("badge").toBadge(),
                        muted = o.optBoolean("muted"),
                        at = o.optJSONObject("last")?.optLong("at") ?: 0L,
                    ),
                )
            }
        }
        if (groups != null) {
            for (i in 0 until groups.length()) {
                val o = groups.optJSONObject(i) ?: continue
                val id = o.optString("id")
                if (id.isEmpty()) continue
                val last = o.optJSONObject("last")
                val kind = last?.optString("kind").orEmpty()
                val mine = last?.optBoolean("mine") == true
                val rawText = last?.optString("text").orEmpty()
                val senderName = last?.optJSONObject("sender")?.optString("name").orEmpty()
                val previewText: String
                val previewKind: String
                if (kind == "sys") {
                    previewText = groupSysText(
                        ctx, last?.optString("sys").orEmpty(), last?.optString("value").orEmpty(), mine,
                        last?.optJSONObject("actor")?.optString("name").orEmpty(), last?.optJSONObject("target")?.optString("name").orEmpty(),
                    )
                    previewKind = "text"
                } else if (kind == "poll") {
                    previewText = "📊 " + rawText
                    previewKind = "text"
                } else if (kind == "blocked") {
                    previewText = ctx.getString(R.string.group_blocked_msg)
                    previewKind = "text"
                } else if (kind == "text" && rawText.isNotEmpty()) {
                    val who = if (mine) ctx.getString(R.string.group_you) else senderName
                    previewText = if (who.isBlank()) rawText else who + ": " + rawText
                    previewKind = "text"
                } else {
                    previewText = rawText
                    previewKind = if (kind == "deleted") "text" else kind
                }
                out.add(
                    ChatThread(
                        name = o.optString("name"),
                        hash = "@group:" + id,
                        lastText = if (o.optBoolean("mention") && o.optInt("unread") > 0) "@ " + previewText else previewText,
                        lastKind = previewKind,
                        lastDeleted = last?.optBoolean("deleted") == true,
                        nick = "",
                        lastSeen = false,
                        unread = o.optInt("unread"),
                        muted = o.optBoolean("muted"),
                        group = true,
                        avatarV = o.optInt("avatarV"),
                        at = last?.optLong("at") ?: 0L,
                    ),
                )
            }
        }
        return if (groups != null && groups.length() > 0) out.sortedByDescending { it.at } else out
    }

    // the inbox as it was last time, on screen at once; the fresh one replaces it a moment later
    LaunchedEffect(Unit) {
        if (threads.isEmpty()) {
            val saved = net.peek("/candy/dm/inbox")
            if (saved != null && threads.isEmpty()) {
                threads = parseThreads(saved.optJSONArray("threads"), saved.optJSONArray("groups"))
                loading = false
            }
        }
    }

    PollingEffect(Triple(refreshKey, tick, Events.dmTick), { if (Events.connected) 60_000L else 30_000L }) {
        // the lists are independent, so they are asked for together instead of one after the other
        val (r, f, fl, me, fd) = coroutineScope {
            val a = async { net.get("/candy/dm/inbox") }
            val b = async { net.get("/candy/flows") }
            val c = async { net.get("/candy/flares") }
            val d = async { net.get("/candy/me") }
            val e = async { net.get("/candy/feed") }
            listOf(a.await(), b.await(), c.await(), d.await(), e.await())
        }
        loading = false
        if (r.ok) {
            threads = parseThreads(r.body?.optJSONArray("threads"), r.body?.optJSONArray("groups"))
            error = ""
        } else {
            error = r.message(ctx)
        }
        if (f.ok) flows = f.body?.optJSONArray("flows").toFlows()
        if (fl.ok) flareFriends = fl.body?.optJSONArray("friends").toFlareFriends()
        if (me.ok) {
            myDrifts = me.body?.optJSONArray("drifts").toDrifts()
            myHash = me.body?.optString("hash").orEmpty()
            myName = me.body?.optString("name").orEmpty()
            driftSlots = me.body?.optInt("driftSlots", 1) ?: 1
        }
        if (fd.ok) otherDrifts = fd.body?.optJSONArray("items").toDrifts()
    }

    fun answer(path: String, hash: String) {
        scope.launch {
            val r = net.post(path, JSONObject().put("hash", bareHash(hash)))
            if (r.ok) tick++ else error = r.message(ctx)
        }
    }
    fun exitSelection() { selecting = false; selected = emptySet() }
    // value: true = until I unmute, false = unmute now, a number = until that time (milliseconds)
    fun applyMute(hashes: Set<String>, value: Any) {
        scope.launch {
            for (h in hashes) {
                if (h.startsWith("@group:")) {
                    net.post("/candy/group/settings", JSONObject().put("gid", h.removePrefix("@group:")).put("mute", value))
                } else {
                    net.post("/candy/dm/settings", JSONObject().put("hash", bareHash(h)).put("mute", value))
                }
            }
            exitSelection()
            tick++
        }
    }
    fun deleteChats(hashes: Set<String>) {
        scope.launch {
            // a group is not deleted from the list: leaving it is done from its info screen
            for (h in hashes) if (!h.startsWith("@group:")) net.post("/candy/dm/clear", JSONObject().put("hash", bareHash(h)))
            threads = threads.filter { it.hash !in hashes || it.group }
            exitSelection()
            tick++
        }
    }
    fun toggle(hash: String) { selected = if (hash in selected) selected - hash else selected + hash }

    BackHandler(enabled = selecting) { exitSelection() }

    if (composingDrift) {
        DriftComposer(
            net = net,
            onDismiss = { composingDrift = false },
            onPosted = {
                composingDrift = false
                tick++
            },
        )
    }
    val toView = viewingDrift
    if (toView != null) DriftViewerSheet(net, toView, onDismiss = { viewingDrift = null })
    val toEdit = editingDrift
    if (toEdit != null) {
        DriftEditor(
            net = net,
            drift = toEdit,
            onDismiss = { editingDrift = null },
            onSaved = {
                editingDrift = null
                tick++
            },
        )
    }
    val muting = muteTargets
    if (muting != null) {
        AlertDialog(
            onDismissRequest = { muteTargets = null },
            title = { Text(stringResource(R.string.chat_mute_title)) },
            text = {
                Column {
                    val rows = listOf(
                        stringResource(R.string.chat_mute_1h) to { applyMute(muting, System.currentTimeMillis() + 3_600_000L) },
                        stringResource(R.string.chat_mute_1d) to { applyMute(muting, System.currentTimeMillis() + 86_400_000L) },
                        stringResource(R.string.chat_mute_forever) to { applyMute(muting, true) },
                    )
                    for ((label, act) in rows) {
                        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable { muteTargets = null; act() }.padding(vertical = 12.dp, horizontal = 8.dp))
                    }
                    if (threads.any { it.hash in muting && it.muted }) {
                        Text(stringResource(R.string.chat_unmute), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable { muteTargets = null; applyMute(muting, false) }.padding(vertical = 12.dp, horizontal = 8.dp))
                    }
                }
            },
            confirmButton = { TextButton(onClick = { muteTargets = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    val deleting = deleteTargets
    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { deleteTargets = null },
            title = { Text(stringResource(R.string.chat_delete_title)) },
            text = { Text(stringResource(R.string.chat_delete_confirm, deleting.size)) },
            confirmButton = { TextButton(onClick = { deleteTargets = null; deleteChats(deleting) }) { Text(stringResource(R.string.chat_delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleteTargets = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    val leaving = leaveGroup
    if (leaving != null) {
        AlertDialog(
            onDismissRequest = { leaveGroup = null },
            title = { Text(stringResource(R.string.group_leave)) },
            text = { Text(stringResource(R.string.group_leave_confirm, leaving.name)) },
            confirmButton = {
                TextButton(onClick = {
                    leaveGroup = null
                    scope.launch {
                        val r = net.post("/candy/group/leave", JSONObject().put("gid", leaving.hash.removePrefix("@group:")))
                        if (r.ok) threads = threads.filter { it.hash != leaving.hash }
                    }
                }) { Text(stringResource(R.string.group_leave), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { leaveGroup = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    if (newGroup) {
        NewGroupScreen(
            net = net,
            onBack = { newGroup = false },
            onCreated = { gid -> newGroup = false; tick++; onOpenChat("@group:" + gid) },
        )
        return
    }
    if (newMessage) {
        NewMessageScreen(
            net = net,
            onBack = { newMessage = false },
            onOpenChat = { newMessage = false; onOpenChat(it) },
            onOpenAi = { newMessage = false; onOpenAi() },
            onNewGroup = { newMessage = false; newGroup = true },
        )
        return
    }

    val flareOf = flareFriends.associateBy { it.hash }
    val q = query.trim().lowercase()
    val shown = if (q.isEmpty()) threads else threads.filter {
        it.name.lowercase().contains(q) || it.nick.lowercase().contains(q) || it.hash.lowercase().contains(q) || it.lastText.lowercase().contains(q)
    }

    Column(Modifier.fillMaxSize()) {
        // header: select chats | my name | Candy | new message
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (selecting) {
                AppIconButton(Icons.Rounded.Close, null, { exitSelection() })
                Text(
                    stringResource(R.string.chats_selected, selected.size), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                )
                AppIconButton(Icons.Rounded.NotificationsOff, stringResource(R.string.chat_mute), { if (selected.isNotEmpty()) muteTargets = selected })
                AppIconButton(Icons.Rounded.Delete, stringResource(R.string.chat_delete), { if (selected.isNotEmpty()) deleteTargets = selected })
            } else {
                AppIconButton(Icons.Rounded.Checklist, null, { selecting = true })
                Text(
                    myName.ifBlank { stringResource(R.string.chats_title) },
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text("🍬", fontSize = 24.sp, modifier = Modifier.clip(CircleShape).clickable(onClick = onOpenAi).padding(8.dp))
                AppIconButton(Icons.Rounded.Edit, null, { newMessage = true })
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = LocalBarInset.current),
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "search") {
                Row(
                    Modifier.fillMaxWidth().padding(top = 4.dp).clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = query, onValueChange = { query = it.take(60) }, singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            Box {
                                if (query.isEmpty()) Text(stringResource(R.string.chats_search), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
                                inner()
                            }
                        },
                    )
                }
            }
            // drifts: mine first (or an empty one to start writing), then the people I follow
            item(key = "drifts") {
                DriftsStrip(
                    net = net, myHash = myHash, mine = myDrifts, others = otherDrifts, slots = driftSlots,
                    onCompose = { composingDrift = true },
                    onEditMine = { editingDrift = it },
                    onOpenOther = { viewingDrift = it },
                    onOpenChat = onOpenChat,
                )
            }
            item(key = "line") { Box(Modifier.fillMaxWidth().padding(vertical = 4.dp).height(1.dp).background(CandyBrand.hairline())) }
            item { ErrorText(error) { tick++ } }

            if (flows.isNotEmpty() && q.isEmpty()) {
                item { SectionTitle(stringResource(R.string.flow_title)) }
                items(flows) { f ->
                    CandyCard(Modifier.fillMaxWidth().clickable { onOpenChat(f.peerHash) }) {
                        Row(
                            Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Avatar(f.peerHash, net.token, 44.dp)
                            Column(Modifier.weight(1f)) {
                                Text(
                                    f.peerName.ifBlank { f.peerHash },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (f.status == "active") {
                                    Muted(if (f.atRisk) "⏳ " + stringResource(R.string.flow_at_risk, hoursLeft(f.msLeft)) else stringResource(R.string.flow_rule))
                                } else if (f.incoming) {
                                    Muted(stringResource(R.string.flow_incoming, f.peerName.ifBlank { f.peerHash }))
                                } else {
                                    Muted(stringResource(R.string.flow_sent))
                                }
                            }
                            if (f.status == "active") {
                                Text(ChatPrefs.flowEmoji(ctx) + " " + f.streak, style = MaterialTheme.typography.titleMedium)
                            } else if (f.incoming) {
                                Column {
                                    Button(onClick = { answer("/candy/flow/accept", f.peerHash) }) { Text(stringResource(R.string.flow_accept)) }
                                    TextButton(onClick = { answer("/candy/flow/end", f.peerHash) }) { Text(stringResource(R.string.flow_decline)) }
                                }
                            }
                        }
                    }
                }
            }

            if (loading) item { SkeletonCards(4, tall = false) }
            if (!loading && error.isEmpty() && shown.isEmpty()) {
                item { EmptyState(Icons.Outlined.ChatBubbleOutline, stringResource(R.string.chats_empty)) }
            }
            val seenInList = ChatPrefs.seenPlace(ctx) == "list"
            items(shown, key = { it.hash }) { t ->
                val flare = flareOf[t.hash]
                val picked = t.hash in selected
                Box {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (picked) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent)
                            .combinedClickable(
                                onClick = { if (selecting) toggle(t.hash) else onOpenChat(t.hash) },
                                onLongClick = { if (selecting) toggle(t.hash) else menuFor = t.hash },
                            )
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (selecting) {
                            Icon(
                                if (picked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, contentDescription = null,
                                tint = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (t.group) GroupAvatar(56.dp, gid = t.hash.removePrefix("@group:"), version = t.avatarV, token = net.token) else Avatar(t.hash, net.token, 56.dp)
                        Column(Modifier.weight(1f)) {
                            NameWithBadge(t.nick.ifBlank { t.name.ifBlank { t.hash } }, t.verified, MaterialTheme.typography.titleSmall, FontWeight.Bold, t.badge)
                            val previewIcon: ImageVector? = when {
                                t.lastDeleted -> Icons.Rounded.Block
                                t.lastKind == "sys" -> Icons.Rounded.Settings
                                t.lastKind == "image" -> Icons.Rounded.Image
                                t.lastText.isNotEmpty() -> null
                                t.lastKind == "voice" -> Icons.Rounded.Mic
                                t.lastKind == "sticker" -> Icons.Rounded.EmojiEmotions
                                t.lastKind == "track" -> Icons.Rounded.Image
                                else -> Icons.Rounded.PlayCircle
                            }
                            val previewText = when {
                                t.lastDeleted -> stringResource(R.string.chat_last_deleted).removePrefix("🚫").trim()
                                t.lastKind == "sys" -> ""
                                t.lastKind == "image" -> if (t.lastText.isNotEmpty()) t.lastText else stringResource(R.string.chat_kind_image)
                                t.lastText.isNotEmpty() -> t.lastText
                                t.lastKind == "voice" -> stringResource(R.string.chat_kind_voice)
                                t.lastKind == "sticker" -> stringResource(R.string.chat_kind_sticker)
                                t.lastKind == "track" -> stringResource(R.string.chat_kind_track)
                                else -> stringResource(R.string.chat_kind_loop)
                            }
                            val previewColor = if (t.unread > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (previewIcon != null) Icon(previewIcon, contentDescription = null, tint = previewColor, modifier = Modifier.size(16.dp))
                                Text(
                                    previewText,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = previewColor,
                                    fontWeight = if (t.unread > 0) FontWeight.Bold else FontWeight.Normal,
                                )
                            }
                        }
                        // on the right: muted bell, the Flare streak (small, next to the eye), then unread count or the eye
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (t.muted) Icon(Icons.Rounded.NotificationsOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            if (flare != null && (flare.streak > 0 || flare.unopened > 0)) {
                                Row(
                                    Modifier
                                        .clip(CircleShape)
                                        .then(if (flare.unopened > 0) Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)).clickable { onOpenFlare(t.hash) } else Modifier)
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(ChatPrefs.flareEmoji(ctx), fontSize = 14.sp)
                                    Text(" " + flare.streak, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (t.unread > 0) {
                                Box(
                                    Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary).padding(horizontal = 8.dp, vertical = 2.dp),
                                ) { Text(t.unread.toString(), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelSmall) }
                            } else if (t.lastSeen && seenInList) {
                                // the other person read my last message (it never shows together with the unread count: that one is about their messages)
                                Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    DropdownMenu(expanded = menuFor == t.hash, onDismissRequest = { menuFor = null }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(if (t.muted) R.string.chat_unmute else R.string.chat_mute)) },
                            onClick = { menuFor = null; if (t.muted) applyMute(setOf(t.hash), false) else muteTargets = setOf(t.hash) },
                        )
                        if (!t.group) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.chat_delete), color = MaterialTheme.colorScheme.error) },
                                onClick = { menuFor = null; deleteTargets = setOf(t.hash) },
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.group_leave), color = MaterialTheme.colorScheme.error) },
                                onClick = { menuFor = null; leaveGroup = t },
                            )
                        }
                    }
                }
            }
            item { Column(Modifier.padding(bottom = 16.dp)) {} }
        }
    }
}

/** The drift this message answers, shown above it like a quote. */
@Composable
private fun DriftQuote(text: String, textColor: Color) {
    Box(Modifier.clip(MaterialTheme.shapes.extraSmall).background(Color(0x22000000)).padding(6.dp)) {
        Column {
            Text("💭 " + stringResource(R.string.drift_quote_label), color = textColor, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text(text, color = textColor, style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuoteBlock(m: ChatMsg, who: String, textColor: Color) {
    val snippet = when (m.replyKind) {
        "sticker" -> "😊 " + stringResource(R.string.chat_kind_sticker)
        "loop" -> "🎬 " + stringResource(R.string.chat_kind_loop)
        "track" -> "🖼️ " + stringResource(R.string.chat_kind_track)
        "voice" -> "🎤 " + stringResource(R.string.chat_kind_voice)
        "image" -> "📷 " + stringResource(R.string.chat_kind_image)
        else -> m.replyText
    }
    Box(Modifier.clip(MaterialTheme.shapes.extraSmall).background(Color(0x22000000)).padding(6.dp)) {
        Column {
            Text(who, color = textColor, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text(snippet, color = textColor, style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * One conversation: the Flow with this person at the top, messages you can reply to, stickers,
 * and "typing..." when they are writing. New messages arrive every few seconds while it is open
 * (faster while the other person types). A stranger can send two messages; then they must follow you.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    net: Net,
    hash: String,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenLoop: (String, String) -> Unit,
    onOpenPost: (String) -> Unit,
    onOpenSettings: (String) -> Unit,
    onFlare: (String) -> Unit,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val messages = remember { mutableStateListOf<ChatMsg>() }
    var latest by remember { mutableStateOf(0) }
    var peerName by remember { mutableStateOf("") }
    var peerVerified by remember { mutableStateOf(false) }
    var peerBadge by remember { mutableStateOf<Badge?>(null) }
    var peerHash by remember { mutableStateOf(hash) }
    var peerDrifts by remember(hash) { mutableStateOf<List<Drift>>(emptyList()) }
    var peekVisible by remember(hash) { mutableStateOf(false) }
    var viewingPeerDrift by remember { mutableStateOf<Drift?>(null) }
    // their live drift(s) pop up under the header for 10 seconds every time this chat is opened
    LaunchedEffect(hash) {
        val r = net.get("/candy/feed")
        if (r.ok) {
            val theirs = r.body?.optJSONArray("items").toDrifts().filter { bareHash(it.ownerHash) == bareHash(hash) }.sortedBy { it.postedAt }
            if (theirs.isNotEmpty()) {
                peerDrifts = theirs
                peekVisible = true
                delay(10_000)
                peekVisible = false
            }
        }
    }
    var canSend by remember { mutableStateOf(true) }
    var remaining by remember { mutableStateOf<Int?>(null) }
    var flow by remember { mutableStateOf<FlowInfo?>(null) }
    var peerTyping by remember { mutableStateOf(false) }
    var replyTo by remember { mutableStateOf<ChatMsg?>(null) }
    var showStickers by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var tempCounter by remember { mutableStateOf(0) }       // numbers for messages shown before the bot has answered (negative: they never clash with real ones)
    val haptic = rememberAppHaptic()
    var lastTypingSent by remember { mutableStateOf(0L) }
    val listState = rememberLazyListState()
    var selected by remember { mutableStateOf<ChatMsg?>(null) }
    var forwarding by remember { mutableStateOf<ChatMsg?>(null) }
    var stickerMsg by remember { mutableStateOf<ChatMsg?>(null) }
    var imageMsg by remember { mutableStateOf<ChatMsg?>(null) }              // picture open full screen
    var pendingImage by remember { mutableStateOf<Uri?>(null) }              // picked from the gallery, not sent yet
    var pendingPreview by remember { mutableStateOf<Bitmap?>(null) }
    var textSelectN by remember { mutableStateOf(-1) }
    val pins = remember { mutableStateListOf<PinInfo>() }
    var pinIdx by remember { mutableStateOf(0) }
    var rev by remember { mutableStateOf(0) }
    var deleteMode by remember { mutableStateOf("announce") }
    var proposal by remember { mutableStateOf<Boolean?>(null) }     // null: no request, true: mine, false: theirs
    var editing by remember { mutableStateOf<ChatMsg?>(null) }
    var pinning by remember { mutableStateOf<ChatMsg?>(null) }
    var deleting by remember { mutableStateOf<ChatMsg?>(null) }
    var emojiMore by remember { mutableStateOf<ChatMsg?>(null) }
    var seenUpTo by remember { mutableStateOf<Int?>(null) }
    var themeId by remember { mutableStateOf("default") }
    var nickname by remember { mutableStateOf("") }
    var disappearMs by remember { mutableStateOf(0L) }
    var searching by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val hits = remember { mutableStateListOf<SearchHit>() }
    var jumped by remember { mutableStateOf(false) }
    var highlightN by remember { mutableStateOf(-1) }
    val recorder = remember { VoiceRecorder(ctx) }
    var recording by remember { mutableStateOf(false) }
    var recPaused by remember { mutableStateOf(false) }
    var limitReached by remember { mutableStateOf(false) }
    var recElapsed by remember { mutableStateOf(0L) }
    val amps = remember { mutableStateListOf<Float>() }
    var moreMenu by remember { mutableStateOf(false) }
    val menuStyle = remember { ChatPrefs.menuStyle(ctx) }
    val typingStyle = remember { ChatPrefs.typingStyle(ctx) }
    val clipboard = LocalClipboardManager.current
    val maxDrag = with(LocalDensity.current) { 72.dp.toPx() }

    // How many polls in a row brought nothing new. The longer it is quiet, the slower we ask (saves battery, data and the bot).
    var quietRounds by remember { mutableStateOf(0) }
    var showingSaved by remember { mutableStateOf(false) }

    // One answer from the bot, fresh or saved, put on screen. True when it brought something new.
    fun applyThread(body: JSONObject?): Boolean {
        var fresh = false
        val peer = body?.optJSONObject("peer")
        peerName = peer?.optString("name").orEmpty()
        peerVerified = peer?.optBoolean("verified") == true
        peerBadge = peer?.optJSONObject("badge").toBadge()
        peerHash = peer?.optString("hash").orEmpty().ifEmpty { hash }
        val arr = body?.optJSONArray("messages")
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val m = arr.optJSONObject(i)?.toChatMsg() ?: continue
                if (!jumped && !m.hidden && messages.none { it.n == m.n }) {
                    messages.add(m)
                    fresh = true
                }
            }
        }
        latest = maxOf(latest, body?.optInt("latest", latest) ?: latest)
        // old messages that were edited, reacted to or deleted, and ones that vanished without a trace
        val changes = body?.optJSONArray("changes")
        if (changes != null) {
            for (i in 0 until changes.length()) {
                val c = changes.optJSONObject(i)?.toChatMsg() ?: continue
                val idx = messages.indexOfFirst { it.n == c.n }
                if (idx >= 0) {
                    if (c.hidden) messages.removeAt(idx) else messages[idx] = c
                    fresh = true
                }
            }
        }
        val removedArr = body?.optJSONArray("removed")
        if (removedArr != null) {
            for (i in 0 until removedArr.length()) {
                val rn = removedArr.optInt(i)
                if (messages.removeAll { it.n == rn }) fresh = true
            }
        }
        rev = body?.optInt("rev", rev) ?: rev
        val pinArr = body?.optJSONArray("pins")
        if (pinArr != null) {
            val pinList = ArrayList<PinInfo>()
            for (i in 0 until pinArr.length()) {
                val p = pinArr.optJSONObject(i) ?: continue
                val pm = p.optJSONObject("message")?.toChatMsg() ?: continue
                pinList.add(PinInfo(p.optInt("n"), p.optLong("until"), p.optBoolean("mine"), pm))
            }
            pins.clear()
            pins.addAll(pinList)
        }
        val st = body?.optJSONObject("settings")
        if (st != null) {
            deleteMode = st.optString("deleteMode", "announce")
            val pr = st.optJSONObject("proposal")
            proposal = if (pr == null) null else pr.optBoolean("mine")
            themeId = st.optString("theme", "default")
            nickname = st.optString("nick")
            disappearMs = st.optLong("disappear", 0L)
        }
        canSend = body?.optBoolean("canSend", true) ?: true
        remaining = if (body != null && !body.isNull("remaining")) body.optInt("remaining") else null
        flow = body?.optJSONObject("flow")?.toFlow()
        seenUpTo = if (body == null || body.isNull("seenUpTo")) null else body.optInt("seenUpTo")
        peerTyping = body?.optBoolean("typing") == true
        error = ""
        return fresh
    }

    // the chat as it was last time, on screen at once while the fresh answer is on its way
    LaunchedEffect(hash) {
        if (messages.isEmpty() && latest == 0) {
            val saved = net.peek("/candy/dm/thread?hash=" + Uri.encode(bareHash(hash)) + "&after=0&rev=0")
            if (saved != null && messages.isEmpty() && latest == 0) {
                applyThread(saved)
                showingSaved = true
            }
        }
    }

    LaunchedEffect(messages.size) { quietRounds = 0 }

    // A tap from the bot (Events.dmTick) refreshes this at once. While the live line is open the regular round can be slow;
    // while the other person types it stays quick, because nothing taps us when they stop.
    PollingEffect(hash to Events.dmTick, { if (peerTyping) 1500L else if (Events.connected) 25_000L else if (quietRounds >= 6) 10_000L else 5000L }) {
        // while the saved copy is on screen, the first real answer is the whole chat again, and it replaces the copy
        val replacing = showingSaved
        val r = if (replacing) {
            net.get("/candy/dm/thread?hash=" + Uri.encode(bareHash(hash)) + "&after=0&rev=0")
        } else {
            net.get("/candy/dm/thread?hash=" + Uri.encode(bareHash(hash)) + "&after=" + latest + "&rev=" + rev)
        }
        if (r.ok) {
            if (replacing) {
                messages.clear()
                latest = 0
                rev = 0
                showingSaved = false
            }
            val fresh = applyThread(r.body)
            quietRounds = if (fresh || peerTyping) 0 else quietRounds + 1
        } else {
            error = r.message(ctx)
        }
    }

    LaunchedEffect(messages.size) {
        if (!jumped && messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }
    // the three-dots bubble is one more row at the end of the list
    LaunchedEffect(peerTyping) {
        if (peerTyping && typingStyle == "bubble" && messages.isNotEmpty()) listState.animateScrollToItem(messages.size)
    }

    // tell the other person we are typing (at most every 3 seconds)
    LaunchedEffect(input) {
        if (input.isNotBlank()) {
            val now = System.currentTimeMillis()
            if (now - lastTypingSent > 3000) {
                lastTypingSent = now
                net.post("/candy/dm/typing", JSONObject().put("hash", bareHash(hash)))
            }
        }
    }

    // ───── search inside the chat, and jumping to an old message ─────
    LaunchedEffect(searchQuery) {
        if (searchQuery.isBlank()) {
            hits.clear()
            return@LaunchedEffect
        }
        delay(350)
        val r = net.get("/candy/dm/search?hash=" + Uri.encode(bareHash(hash)) + "&q=" + Uri.encode(searchQuery.trim()))
        if (r.ok) {
            val arr = r.body?.optJSONArray("hits")
            val fresh = ArrayList<SearchHit>()
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    fresh.add(SearchHit(o.optInt("n"), o.optBoolean("mine"), o.optString("text"), o.optLong("at")))
                }
            }
            hits.clear()
            hits.addAll(fresh)
        }
    }

    fun jumpTo(n: Int) {
        if (messages.any { it.n == n }) {
            searching = false
            searchQuery = ""
            hits.clear()
            highlightN = n
            return
        }
        scope.launch {
            val r = net.get("/candy/dm/thread?hash=" + Uri.encode(bareHash(hash)) + "&around=" + n)
            if (!r.ok) {
                error = r.message(ctx)
                return@launch
            }
            val arr = r.body?.optJSONArray("messages") ?: return@launch
            val fresh = ArrayList<ChatMsg>()
            for (i in 0 until arr.length()) {
                val m = arr.optJSONObject(i)?.toChatMsg() ?: continue
                if (!m.hidden) fresh.add(m)
            }
            jumped = true
            messages.clear()
            messages.addAll(fresh)
            searching = false
            searchQuery = ""
            hits.clear()
            highlightN = n
        }
    }

    LaunchedEffect(highlightN, messages.size) {
        if (highlightN > 0) {
            val idx = messages.indexOfFirst { it.n == highlightN }
            if (idx >= 0) {
                listState.scrollToItem(idx)
                delay(2200)
                highlightN = -1
            }
        }
    }

    // ───── pictures ─────
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            pendingImage = uri
            editing = null
        }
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
        val quotedMsg = replyTo
        scope.launch {
            busy = true
            error = ""
            val bytes = withContext(Dispatchers.IO) { done.first.readBytes() }
            val up = net.post("/candy/dm/voice/upload", JSONObject().put("audio", Base64.encodeToString(bytes, Base64.NO_WRAP)))
            val voiceId = up.body?.optString("id").orEmpty()
            if (!up.ok || voiceId.isEmpty()) {
                busy = false
                error = up.message(ctx)
                done.first.delete()
                return@launch
            }
            val body = JSONObject().put("hash", bareHash(hash)).put("voice", JSONObject().put("id", voiceId).put("ms", done.second))
            if (quotedMsg != null) body.put("reply", quotedMsg.n)
            val r = net.post("/candy/dm/send", body)
            busy = false
            done.first.delete()
            if (r.ok) {
                r.body?.optJSONObject("message")?.toChatMsg()?.let { m ->
                    if (messages.none { it.n == m.n }) messages.add(m)
                    latest = maxOf(latest, m.n)
                }
                replyTo = null
            } else {
                error = r.message(ctx)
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

    DisposableEffect(Unit) {
        onDispose {
            recorder.cancel()
            VoicePlayer.stop()
        }
    }

    // no notification for the chat you are looking at, and its old one goes away
    DisposableEffect(hash) {
        PushState.openChat = bareHash(hash)
        Push.cancel(ctx, hash)
        onDispose { if (PushState.openChat == bareHash(hash)) PushState.openChat = null }
    }

    fun replaceMsg(m: ChatMsg) {
        val idx = messages.indexOfFirst { it.n == m.n }
        if (idx >= 0) messages[idx] = m
    }

    fun react(m: ChatMsg, emoji: String) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            val r = net.post("/candy/dm/react", JSONObject().put("hash", bareHash(hash)).put("n", m.n).put("emoji", emoji))
            if (r.ok) r.body?.optJSONObject("message")?.toChatMsg()?.let { replaceMsg(it) } else error = r.message(ctx)
        }
    }

    fun deleteMsg(m: ChatMsg) {
        scope.launch {
            val r = net.post("/candy/dm/delete", JSONObject().put("hash", bareHash(hash)).put("n", m.n))
            if (r.ok) {
                if (r.body?.optString("mode") == "silent") {
                    messages.removeAll { it.n == m.n }
                } else {
                    replaceMsg(
                        m.copy(
                            text = "", deleted = true, loopId = null, stickerId = null, trackId = null,
                            replyN = 0, myReaction = null, theirReaction = null, edited = false, voiceMs = null, hasImage = false,
                        ),
                    )
                }
                pins.removeAll { it.n == m.n }
            } else {
                error = r.message(ctx)
            }
        }
    }

    fun hideMsg(m: ChatMsg) {
        scope.launch {
            val r = net.post("/candy/dm/hide", JSONObject().put("hash", bareHash(hash)).put("n", m.n))
            if (r.ok) messages.removeAll { it.n == m.n } else error = r.message(ctx)
        }
    }

    fun pinMsg(m: ChatMsg, duration: String) {
        scope.launch {
            val r = net.post("/candy/dm/pin", JSONObject().put("hash", bareHash(hash)).put("n", m.n).put("duration", duration))
            if (r.ok) {
                val ms = when (duration) {
                    "1h" -> 3_600_000L
                    "24h" -> 86_400_000L
                    "7d" -> 604_800_000L
                    else -> 2_592_000_000L
                }
                pins.removeAll { it.n == m.n }
                pins.add(PinInfo(m.n, System.currentTimeMillis() + ms, true, m))
            } else {
                error = r.message(ctx)
            }
        }
    }

    fun unpinMsg(m: ChatMsg) {
        scope.launch {
            val r = net.post("/candy/dm/unpin", JSONObject().put("hash", bareHash(hash)).put("n", m.n))
            if (r.ok) pins.removeAll { it.n == m.n } else error = r.message(ctx)
        }
    }

    fun applySettings(body: JSONObject?) {
        val st = body?.optJSONObject("settings") ?: return
        deleteMode = st.optString("deleteMode", "announce")
        val pr = st.optJSONObject("proposal")
        proposal = if (pr == null) null else pr.optBoolean("mine")
    }

    fun answerDeleteMode(accept: Boolean) {
        scope.launch {
            val r = net.post("/candy/dm/deletemode/answer", JSONObject().put("hash", bareHash(hash)).put("accept", accept))
            if (r.ok) applySettings(r.body) else error = r.message(ctx)
        }
    }

    // a picture from the gallery: it is shrunk on the phone, uploaded, then sent as a message (the text box becomes its caption)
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
            val up = net.post("/candy/dm/image/upload", JSONObject().put("image", Base64.encodeToString(bytes, Base64.NO_WRAP)))
            val imageId = up.body?.optString("id").orEmpty()
            if (!up.ok || imageId.isEmpty()) {
                busy = false
                error = up.message(ctx)
                return@launch
            }
            val body = JSONObject().put("hash", bareHash(hash)).put("text", caption).put("image", JSONObject().put("id", imageId))
            if (quoted != null) body.put("reply", quoted.n)
            val r = net.post("/candy/dm/send", body)
            busy = false
            if (r.ok) {
                pendingImage = null
                input = ""
                replyTo = null
                val m = r.body?.optJSONObject("message")?.toChatMsg()
                if (m != null && messages.none { it.n == m.n }) {
                    messages.add(m)
                    latest = maxOf(latest, m.n)
                }
                canSend = r.body?.optBoolean("canSend", true) ?: true
                remaining = if (r.body != null && !r.body.isNull("remaining")) r.body.optInt("remaining") else null
            } else {
                error = r.message(ctx)
                if (r.status == 403) canSend = false
            }
        }
    }

    fun send(sticker: String? = null) {
        val picked = pendingImage
        if (picked != null && sticker == null && editing == null) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            sendPicture(picked)
            return
        }
        if (sticker != null) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        // editing a message of mine: the same box, but it changes the old message instead of sending a new one
        val editTarget = editing
        if (editTarget != null && sticker == null) {
            val newText = input.trim()
            if (newText.isEmpty() || busy) return
            scope.launch {
                busy = true
                val r = net.post("/candy/dm/edit", JSONObject().put("hash", bareHash(hash)).put("n", editTarget.n).put("text", newText))
                busy = false
                if (r.ok) {
                    r.body?.optJSONObject("message")?.toChatMsg()?.let { replaceMsg(it) }
                    input = ""
                    editing = null
                    error = ""
                } else {
                    error = r.message(ctx)
                }
            }
            return
        }
        val text = if (sticker == null) input.trim() else ""
        if ((text.isEmpty() && sticker == null) || busy) return
        val quoted = replyTo
        // A text message shows at once, as sent, and the box empties; the real message replaces it when the bot answers.
        // If sending fails it goes back into the box, so nothing typed is lost.
        if (sticker == null) tempCounter -= 1
        val temp: ChatMsg? = if (sticker == null) {
            ChatMsg(
                n = tempCounter, mine = true, text = text, loopId = null, loopOwnerHash = "", loopOwnerName = "", loopGone = false,
                stickerId = null, replyN = quoted?.n ?: 0, replyText = quoted?.text.orEmpty(), replyMine = quoted?.mine ?: false,
                replyKind = "", trackId = null, trackOwnerHash = "", trackOwnerName = "", trackCaption = "", trackHasImage = false,
                trackGone = false, at = System.currentTimeMillis(), edited = false, deleted = false, myReaction = null,
                theirReaction = null, forwarded = false, hidden = false, sys = null, sysValue = "", voiceMs = null,
            )
        } else {
            null
        }
        if (temp != null) {
            messages.add(temp)
            input = ""
            replyTo = null
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        scope.launch {
            busy = true
            val body = JSONObject().put("hash", bareHash(hash)).put("text", text)
            if (sticker != null) body.put("sticker", sticker)
            if (quoted != null) body.put("reply", quoted.n)
            val r = net.post("/candy/dm/send", body)
            busy = false
            if (temp != null) messages.removeAll { it.n == temp.n }
            if (r.ok) {
                replyTo = null
                error = ""
                val m = r.body?.optJSONObject("message")?.toChatMsg()
                if (m != null && messages.none { it.n == m.n }) {
                    messages.add(m)
                    latest = maxOf(latest, m.n)
                }
                canSend = r.body?.optBoolean("canSend", true) ?: true
                remaining = if (r.body != null && !r.body.isNull("remaining")) r.body.optInt("remaining") else null
            } else {
                error = r.message(ctx)
                if (temp != null) {
                    input = text
                    replyTo = quoted
                }
                if (r.status == 403) canSend = false
            }
        }
    }

    fun flowAction(path: String) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            val r = net.post(path, JSONObject().put("hash", bareHash(hash)))
            if (r.ok) {
                flow = r.body?.optJSONObject("flow")?.toFlow()
                error = ""
            } else {
                error = r.message(ctx)
            }
        }
    }

    fun copyMsg(m: ChatMsg) {
        if (m.text.isNotEmpty()) {
            clipboard.setText(AnnotatedString(m.text))
            Toast.makeText(ctx, ctx.getString(R.string.msg_copied), Toast.LENGTH_SHORT).show()
        }
    }

    var confirmFlow by remember { mutableStateOf(false) }
    val shownName = nickname.ifBlank { peerName.ifBlank { peerHash } }
    val theme = chatThemeOf(themeId)

    Column(
        Modifier
            .fillMaxSize()
            .then(
                (if (MaterialTheme.colorScheme.background.luminance() < 0.5f) theme.bgDark else theme.bg)
                    ?.let { Modifier.background(it) } ?: Modifier,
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
        val sel = selected
        if (searching) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AppIconButton(Icons.Rounded.Close, null, { searching = false; searchQuery = ""; hits.clear() })
                Field(stringResource(R.string.chat_search_hint), searchQuery, { searchQuery = it.take(40) }, modifier = Modifier.weight(1f))
            }
        } else if (sel != null && menuStyle == "bar") {
            // a message is selected: the bar on top turns into its actions, with the reactions under it
            Column(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AppIconButton(Icons.Rounded.Close, null, { selected = null })
                    Text("1", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    if (!sel.deleted) {
                        AppIconButton(Icons.AutoMirrored.Rounded.Reply, null, { replyTo = sel; selected = null })
                        AppIconButton(Icons.Rounded.ContentCopy, null, { copyMsg(sel); selected = null }, enabled = sel.text.isNotEmpty())
                        AppIconButton(Icons.AutoMirrored.Rounded.ArrowForward, null, { forwarding = sel; selected = null }, enabled = sel.voiceMs == null && !sel.hasImage)
                        AppIconButton(Icons.Rounded.Delete, null, { deleting = sel; selected = null })
                        Box {
                            AppIconButton(Icons.Rounded.MoreVert, null, { moreMenu = true })
                            DropdownMenu(expanded = moreMenu, onDismissRequest = { moreMenu = false }) {
                                if (sel.text.isNotEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.msg_action_select_text)) },
                                        onClick = { moreMenu = false; textSelectN = sel.n; selected = null },
                                    )
                                }
                                ExtraMenuItems(
                                    m = sel,
                                    pinned = pins.any { it.n == sel.n },
                                    onEdit = { moreMenu = false; editing = sel; input = sel.text; replyTo = null; selected = null },
                                    onPin = { moreMenu = false; pinning = sel; selected = null },
                                    onUnpin = { moreMenu = false; unpinMsg(sel); selected = null },
                                    onDelete = { moreMenu = false; deleting = sel; selected = null },
                                    showDelete = false,
                                )
                            }
                        }
                    }
                }
                if (!sel.deleted) {
                    ReactionRow(
                        onPick = { e -> react(sel, e); selected = null },
                        onMore = { emojiMore = sel; selected = null },
                    )
                }
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
                Row(
                    Modifier.weight(1f).clickable { onOpenSettings(peerHash) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Avatar(peerHash, net.token, 40.dp)
                    Column {
                        NameWithBadge(shownName, peerVerified, MaterialTheme.typography.titleMedium, null, peerBadge)
                        if (peerTyping && typingStyle == "text") {
                            Text(stringResource(R.string.chat_typing), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        if (disappearMs > 0L && !(peerTyping && typingStyle == "text")) {
                            Text("⏳ " + durationText(disappearMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (flow == null) {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).clickable { confirmFlow = true },
                        contentAlignment = Alignment.Center,
                    ) { Text(ChatPrefs.flowEmoji(ctx), style = MaterialTheme.typography.titleMedium) }
                }
                AppIconButton(Icons.Rounded.Search, null, { searching = true })
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(CandyBrand.hairline()))
        }

        // the other person asked for silent deleting
        if (proposal == false) {
            CandyCard(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.msg_delete_proposal_theirs, shownName), style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { answerDeleteMode(true) }) { Text(stringResource(R.string.msg_accept)) }
                        TextButton(onClick = { answerDeleteMode(false) }) { Text(stringResource(R.string.msg_decline)) }
                    }
                }
            }
        }

        // pinned messages: tap to jump to the next one
        if (pins.isNotEmpty()) {
            val pin = pins[pinIdx % pins.size]
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clickable {
                        val idx = messages.indexOfFirst { it.n == pin.n }
                        if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) } else jumpTo(pin.n)
                        pinIdx = (pinIdx + 1) % pins.size
                    },
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.PushPin, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        msgPreview(pin.msg),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (pins.size > 1) Muted((pinIdx % pins.size + 1).toString() + "/" + pins.size)
                }
            }
        }

        val f = flow
        // no more "Start a Flow" strip over the chat: starting one is the flame in the top bar
        if (f != null) CandyCard(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (f == null) {
                    TextButton(onClick = { flowAction("/candy/flow/request") }) {
                        Text(ChatPrefs.flowEmoji(ctx) + " " + stringResource(R.string.flow_start))
                    }
                } else if (f.status == "pending") {
                    if (f.incoming) {
                        Text(stringResource(R.string.flow_incoming, shownName), style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { flowAction("/candy/flow/accept") }) { Text(stringResource(R.string.flow_accept)) }
                            TextButton(onClick = { flowAction("/candy/flow/end") }) { Text(stringResource(R.string.flow_decline)) }
                        }
                    } else {
                        Muted(stringResource(R.string.flow_sent))
                        TextButton(onClick = { flowAction("/candy/flow/end") }) { Text(stringResource(R.string.flow_cancel)) }
                    }
                } else {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(ChatPrefs.flowEmoji(ctx) + " " + f.streak, style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { flowAction("/candy/flow/end") }) { Text(stringResource(R.string.flow_end)) }
                    }
                    Muted((if (f.iSent) "✅ " else "⬜ ") + stringResource(if (f.iSent) R.string.flow_you_sent else R.string.flow_you_not))
                    Muted((if (f.theySent) "✅ " else "⬜ ") + stringResource(if (f.theySent) R.string.flow_they_sent else R.string.flow_they_not, shownName))
                    if (f.atRisk) {
                        Text(
                            "⏳ " + stringResource(R.string.flow_at_risk, hoursLeft(f.msLeft)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Muted(stringResource(R.string.flow_hint))
                }
            }
        }

        if (searching && searchQuery.isNotBlank()) {
            SearchResults(hits, shownName, { n -> jumpTo(n) }, Modifier.weight(1f).fillMaxWidth())
        } else {
        // my last message the other person has read gets the little eye
        val lastSeenN = if (ChatPrefs.seenPlace(ctx) != "chat") null
        else seenUpTo?.let { up -> messages.lastOrNull { it.mine && !it.deleted && it.sys == null && it.n > 0 && it.n <= up }?.n }
        Box(Modifier.weight(1f).fillMaxWidth()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            itemsIndexed(messages) { i, m ->
                if (m.sys != null) {
                    SystemNote(m, shownName)
                    return@itemsIndexed
                }
                // messages from the same person close together join up into one block, and a new day gets its own label
                val prev = messages.getOrNull(i - 1)
                val next = messages.getOrNull(i + 1)
                val newDay = prev == null || dayOf(prev.at) != dayOf(m.at)
                val joinsPrev = !newDay && prev != null && prev.sys == null && !prev.deleted && prev.mine == m.mine && m.at - prev.at < 300_000L
                val joinsNext = next != null && next.sys == null && !next.deleted && next.mine == m.mine &&
                    dayOf(next.at) == dayOf(m.at) && next.at - m.at < 300_000L
                val big = 20.dp
                val small = 6.dp
                val bubbleShape = if (m.mine) {
                    RoundedCornerShape(topStart = big, topEnd = if (joinsPrev) small else big, bottomEnd = if (joinsNext) small else big, bottomStart = big)
                } else {
                    RoundedCornerShape(topStart = if (joinsPrev) small else big, topEnd = big, bottomEnd = big, bottomStart = if (joinsNext) small else big)
                }
                val mineColor = theme.mine ?: MaterialTheme.colorScheme.primary
                val mineBrush = Brush.linearGradient(
                    listOf(mineColor, if (theme.mine == null) lerp(mineColor, MaterialTheme.colorScheme.tertiary, 0.55f) else lerp(mineColor, Color.Black, 0.18f)),
                )
                val isSel = selected?.n == m.n
                var drag by remember(m.n) { mutableStateOf(0f) }
                var dragging by remember(m.n) { mutableStateOf(false) }
                val shownDrag by animateFloatAsState(if (dragging) drag else 0f, label = "swipe")
                Column(Modifier.fillMaxWidth().padding(top = if (joinsPrev || i == 0) 0.dp else 6.dp)) {
                if (newDay) DayChip(m.at)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(if ((isSel && menuStyle == "bar") || highlightN == m.n) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else Color.Transparent)
                        .pointerInput(m.n) {
                            // swipe a message sideways to reply to it
                            detectHorizontalDragGestures(
                                onDragStart = { dragging = true },
                                onDragEnd = {
                                    if (abs(drag) > maxDrag * 0.7f) replyTo = m
                                    dragging = false
                                    drag = 0f
                                },
                                onDragCancel = {
                                    dragging = false
                                    drag = 0f
                                },
                                onHorizontalDrag = { change, amount ->
                                    change.consume()
                                    drag = (drag + amount).coerceIn(-maxDrag, maxDrag)
                                },
                            )
                        },
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Reply,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(if (drag < 0f) Alignment.CenterEnd else Alignment.CenterStart)
                            .padding(horizontal = 16.dp)
                            .alpha((abs(shownDrag) / maxDrag).coerceIn(0f, 1f)),
                    )
                    Row(
                        Modifier.fillMaxWidth().offset { IntOffset(shownDrag.roundToInt(), 0) },
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = if (m.mine) Arrangement.End else Arrangement.Start,
                    ) {
                      Column(horizontalAlignment = if (m.mine) Alignment.End else Alignment.Start) {
                        if (m.deleted) {
                            Text(
                                if (m.mine) stringResource(R.string.msg_deleted_mine) else stringResource(R.string.msg_deleted_theirs, shownName),
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            )
                        } else {
                        val stickerId = m.stickerId
                        val quoteWho = if (m.replyMine) stringResource(R.string.nav_me) else shownName
                        if (stickerId != null) {
                            Column(horizontalAlignment = if (m.mine) Alignment.End else Alignment.Start) {
                                if (m.forwarded) ForwardedLabel(MaterialTheme.colorScheme.onSurfaceVariant)
                                if (m.replyN > 0) QuoteBlock(m, quoteWho, MaterialTheme.colorScheme.onSurface)
                                StickerImage(
                                    stickerId, net.token, 120.dp,
                                    Modifier.combinedClickable(onClick = { stickerMsg = m }, onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); selected = m }),
                                )
                            }
                        } else {
                            Column(
                                Modifier
                                    .widthIn(max = 280.dp)
                                    .clip(bubbleShape)
                                    .combinedClickable(onClick = {}, onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); selected = m })
                                    .then(if (m.mine) Modifier.background(mineBrush) else Modifier.background(theme.other ?: MaterialTheme.colorScheme.surfaceContainerHigh))
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                val textColor = if (m.mine) (theme.onMine ?: MaterialTheme.colorScheme.onPrimary) else (theme.onOther ?: MaterialTheme.colorScheme.onSurface)
                                if (m.forwarded) ForwardedLabel(textColor.copy(alpha = 0.8f))
                                if (m.replyN > 0) QuoteBlock(m, quoteWho, textColor)
                                if (m.driftText.isNotEmpty()) DriftQuote(m.driftText, textColor)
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
                                val vms = m.voiceMs
                                if (vms != null) VoiceBubble(net, peerHash, m.n, vms, textColor)
                                if (m.hasImage) {
                                    ChatImage(
                                        net = net,
                                        peerHash = peerHash,
                                        n = m.n,
                                        w = m.imageW,
                                        h = m.imageH,
                                        onClick = { imageMsg = m },
                                        onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); selected = m },
                                    )
                                }
                                if (m.text.isNotEmpty()) {
                                    if (textSelectN == m.n) {
                                        SelectionContainer { Text(m.text, color = textColor) }
                                    } else {
                                        Text(m.text, color = textColor)
                                    }
                                }
                                if (m.edited) {
                                    Text(stringResource(R.string.msg_edited), color = textColor.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                                }
                                // the time, small, at the end of the last message of a block
                                if (!joinsNext) {
                                    Text(
                                        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(m.at)),
                                        color = textColor.copy(alpha = 0.6f),
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.align(Alignment.End),
                                    )
                                }
                            }
                        }
                        ReactionChips(m) { react(m, m.myReaction.orEmpty()) }
                        if (m.mine && m.n == lastSeenN) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp).size(14.dp))
                        }
                        }
                      }
                    }
                    DropdownMenu(expanded = isSel && menuStyle == "popup" && !m.deleted, onDismissRequest = { selected = null }) {
                        ReactionRow(
                            onPick = { e -> react(m, e); selected = null },
                            onMore = { emojiMore = m; selected = null },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.msg_action_reply)) },
                            onClick = { replyTo = m; selected = null },
                        )
                        if (m.text.isNotEmpty()) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.msg_action_copy)) },
                                onClick = { copyMsg(m); selected = null },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.msg_action_select_text)) },
                                onClick = { textSelectN = m.n; selected = null },
                            )
                        }
                        if (m.voiceMs == null && !m.hasImage) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.msg_action_forward)) },
                                onClick = { forwarding = m; selected = null },
                            )
                        }
                        ExtraMenuItems(
                            m = m,
                            pinned = pins.any { it.n == m.n },
                            onEdit = { editing = m; input = m.text; replyTo = null; selected = null },
                            onPin = { pinning = m; selected = null },
                            onUnpin = { unpinMsg(m); selected = null },
                            onDelete = { deleting = m; selected = null },
                            showDelete = true,
                        )
                    }
                }
                }
            }
            if (peerTyping && typingStyle == "bubble") {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        TypingBubbleView(
                            shape = ChatPrefs.typingShape(ctx, peerHash),
                            bubble = theme.other ?: MaterialTheme.colorScheme.surfaceContainerHigh,
                            dot = theme.onOther ?: MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
            // the drift of the person I am chatting with, shown for 10 seconds each time I open the chat, tail pointing up at their photo
            androidx.compose.animation.AnimatedVisibility(
                visible = peekVisible && peerDrifts.isNotEmpty(),
                modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp),
                enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.slideInVertically { -it / 3 },
                exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.slideOutVertically { -it / 3 },
            ) {
                DriftStack(peerDrifts, net.token, maxWidth = 280.dp, bubbleOnly = true, tailUp = true, onClick = { viewingPeerDrift = it })
            }
        }

        }

        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ErrorText(error)
            if (jumped) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.clickable {
                        messages.clear()
                        latest = 0
                        jumped = false
                    },
                ) {
                    Text(
                        "⬇  " + stringResource(R.string.chat_back_latest),
                        Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            val left = remaining
            val quoted = replyTo
            if (!canSend) {
                Text(
                    stringResource(R.string.chat_limited, shownName),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(
                    onClick = {
                        scope.launch {
                            val r = net.post("/candy/follow", JSONObject().put("hash", bareHash(hash)))
                            if (r.ok && r.body?.optBoolean("requested") == true) {
                                // a private account: it has to accept first
                                error = ctx.getString(R.string.prof_request_sent)
                            } else if (r.ok) {
                                canSend = true
                                remaining = null
                                error = ""
                            } else {
                                error = r.message(ctx)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.prof_follow)) }
            } else {
                if (left != null) Muted(stringResource(R.string.chat_remaining, left))
                val ed = editing
                if (ed != null) {
                    ComposerNote(Icons.Rounded.Edit, stringResource(R.string.msg_editing), ed.text.take(80)) { editing = null; input = "" }
                }
                if (quoted != null) {
                    val quotedText = when {
                        quoted.stickerId != null -> stringResource(R.string.chat_kind_sticker)
                        quoted.loopId != null -> stringResource(R.string.chat_kind_loop)
                        quoted.voiceMs != null -> stringResource(R.string.chat_kind_voice)
                        quoted.hasImage && quoted.text.isEmpty() -> stringResource(R.string.chat_kind_image)
                        else -> quoted.text.take(80)
                    }
                    ComposerNote(
                        Icons.AutoMirrored.Rounded.Reply,
                        stringResource(R.string.chat_replying, if (quoted.mine) stringResource(R.string.nav_me) else shownName),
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
                    val barColor = theme.other ?: MaterialTheme.colorScheme.surfaceContainerHigh
                    val onBar = theme.onOther ?: MaterialTheme.colorScheme.onSurface
                    val onBarMuted = (theme.onOther ?: MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.72f)
                    val accent = theme.mine ?: MaterialTheme.colorScheme.primary
                    val onAccent = theme.onMine ?: MaterialTheme.colorScheme.onPrimary
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = barColor,
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            AppIconButton(Icons.Rounded.EmojiEmotions, null, { showStickers = true }, tint = onBarMuted)
                            Box(Modifier.weight(1f).padding(vertical = 10.dp)) {
                                if (input.isEmpty()) {
                                    Text(stringResource(R.string.chat_hint), color = onBarMuted)
                                }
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
                            AppIconButton(Icons.Rounded.PhotoCamera, null, { onFlare(peerHash) }, tint = onBarMuted)
                        }
                    }
                    val canPost = !busy && (input.isNotBlank() || pendingImage != null)
                    val showMic = input.isBlank() && editing == null && pendingImage == null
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
    }

    val peerToView = viewingPeerDrift
    if (peerToView != null) DriftViewerSheet(net, peerToView, onDismiss = { viewingPeerDrift = null })

    if (confirmFlow) {
        AlertDialog(
            onDismissRequest = { confirmFlow = false },
            title = { Text(ChatPrefs.flowEmoji(ctx) + " " + stringResource(R.string.flow_start)) },
            text = { Text(stringResource(R.string.flow_hint)) },
            confirmButton = { TextButton(onClick = { confirmFlow = false; flowAction("/candy/flow/request") }) { Text(stringResource(R.string.flow_start)) } },
            dismissButton = { TextButton(onClick = { confirmFlow = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    if (showStickers) {
        StickerPicker(
            net = net,
            onPick = { id ->
                showStickers = false
                send(id)
            },
            onDismiss = { showStickers = false },
        )
    }

    val fwd = forwarding
    if (fwd != null) ForwardDialog(net, fwd) { forwarding = null }

    val pinTarget = pinning
    if (pinTarget != null) {
        AlertDialog(
            onDismissRequest = { pinning = null },
            title = { Text(stringResource(R.string.msg_pin_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    for ((key, label) in listOf("1h" to R.string.msg_pin_1h, "24h" to R.string.msg_pin_24h, "7d" to R.string.msg_pin_7d, "30d" to R.string.msg_pin_30d)) {
                        TextButton(onClick = { pinMsg(pinTarget, key); pinning = null }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(label))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { pinning = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    val delTarget = deleting
    if (delTarget != null) {
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.msg_action_delete)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    if (delTarget.mine) {
                        TextButton(onClick = { deleteMsg(delTarget); deleting = null }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.msg_delete_everyone))
                        }
                    }
                    TextButton(onClick = { hideMsg(delTarget); deleting = null }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.msg_delete_me))
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    val emojiTarget = emojiMore
    if (emojiTarget != null) {
        EmojiPickerDialog(onPick = { e -> react(emojiTarget, e); emojiMore = null }, onDismiss = { emojiMore = null })
    }


    val viewing = imageMsg
    if (viewing != null) ImageViewer(net, peerHash, viewing.n) { imageMsg = null }

    val sm = stickerMsg
    val smSticker = sm?.stickerId
    if (sm != null && smSticker != null) {
        ModalBottomSheet(
            onDismissRequest = { stickerMsg = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StickerImage(smSticker, net.token, 240.dp)
                StickerSheetActions(net, smSticker)
                TextButton(onClick = { replyTo = sm; stickerMsg = null }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(Space.sm))
                    Text(stringResource(R.string.msg_action_reply))
                }
                TextButton(onClick = { forwarding = sm; stickerMsg = null }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(Space.sm))
                    Text(stringResource(R.string.msg_action_forward))
                }
            }
        }
    }
}

/** Send a message you got to someone else. The people you talked to last are on top. */
@Composable
private fun ForwardDialog(net: Net, m: ChatMsg, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var recent by remember { mutableStateOf<List<Member>>(emptyList()) }
    var groupTargets by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }   // name to id
    var typed by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val r = net.get("/candy/dm/inbox")
        if (r.ok) {
            val arr = r.body?.optJSONArray("threads")
            val list = ArrayList<Member>()
            if (arr != null) {
                for (i in 0 until minOf(arr.length(), 6)) {
                    val peer = arr.optJSONObject(i)?.optJSONObject("peer") ?: continue
                    list.add(Member(peer.optString("name"), peer.optString("hash")))
                }
            }
            recent = list
            val ga = r.body?.optJSONArray("groups")
            val gl = ArrayList<Pair<String, String>>()
            if (ga != null) {
                for (i in 0 until minOf(ga.length(), 6)) {
                    val o = ga.optJSONObject(i) ?: continue
                    gl.add(o.optString("name") to o.optString("id"))
                }
            }
            groupTargets = gl
        }
    }

    // a group takes the text only (no stickers, loops or songs yet)
    fun sendToGroup(id: String) {
        scope.launch {
            busy = true
            error = ""
            val r = net.post("/candy/group/send", JSONObject().put("gid", id).put("text", m.text).put("fwd", true))
            busy = false
            if (r.ok) done = ctx.getString(R.string.loop_sent) else error = r.message(ctx)
        }
    }

    fun sendTo(hash: String) {
        scope.launch {
            busy = true
            error = ""
            val body = JSONObject().put("hash", bareHash(hash)).put("text", m.text).put("fwd", true)
            m.stickerId?.let { body.put("sticker", it) }
            if (!m.loopGone) m.loopId?.let { body.put("loop", it) }
            if (!m.trackGone) m.trackId?.let { body.put("track", it) }
            val r = net.post("/candy/dm/send", body)
            busy = false
            if (r.ok) done = ctx.getString(R.string.loop_sent) else error = r.message(ctx)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.msg_forward_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (m.text.isNotBlank()) {
                    for ((gName, gid) in groupTargets) {
                        TextButton(onClick = { sendToGroup(gid) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                            Text("👥 " + gName.ifBlank { gid })
                        }
                    }
                }
                for (p in recent) {
                    TextButton(onClick = { sendTo(p.hash) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                        Text(p.name.ifBlank { p.hash })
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

/** The quick reactions in one row, with a plus for the rest. */
@Composable
internal fun ReactionRow(onPick: (String) -> Unit, onMore: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (e in QUICK_REACTIONS) {
                Text(e, fontSize = 26.sp, modifier = Modifier.clip(CircleShape).clickable { onPick(e) }.padding(6.dp))
            }
            Text("＋", fontSize = 24.sp, modifier = Modifier.clip(CircleShape).clickable(onClick = onMore).padding(horizontal = 10.dp, vertical = 6.dp))
        }
    }
}

/** The reactions under a message. Tapping yours takes it back. */
@Composable
private fun ReactionChips(m: ChatMsg, onToggleMine: () -> Unit) {
    val theirs = m.theirReaction
    val mine = m.myReaction
    if (theirs == null && mine == null) return
    Row(Modifier.padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (theirs != null) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Text(theirs, Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
            }
        }
        if (mine != null) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.clickable(onClick = onToggleMine),
            ) {
                Text(mine, Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
            }
        }
    }
}

/** Edit, pin and delete: the actions that depend on whose message it is. */
@Composable
private fun ExtraMenuItems(
    m: ChatMsg,
    pinned: Boolean,
    onEdit: () -> Unit,
    onPin: () -> Unit,
    onUnpin: () -> Unit,
    onDelete: () -> Unit,
    showDelete: Boolean,
) {
    if (canEdit(m)) {
        DropdownMenuItem(text = { Text(stringResource(R.string.msg_action_edit)) }, leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) }, onClick = onEdit)
    }
    if (pinned) {
        DropdownMenuItem(text = { Text(stringResource(R.string.msg_action_unpin)) }, leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null) }, onClick = onUnpin)
    } else {
        DropdownMenuItem(text = { Text(stringResource(R.string.msg_action_pin)) }, leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null) }, onClick = onPin)
    }
    if (showDelete) {
        DropdownMenuItem(text = { Text(stringResource(R.string.msg_action_delete)) }, leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) }, onClick = onDelete)
    }
}

@Composable
internal fun EmojiPickerDialog(onPick: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.msg_react_more)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (row in MORE_REACTIONS.chunked(6)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (e in row) {
                            Text(e, fontSize = 28.sp, modifier = Modifier.clip(CircleShape).clickable { onPick(e) }.padding(6.dp))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
    )
}

@Composable
internal fun ForwardedLabel(color: Color) {
    Text(
        "↪ " + stringResource(R.string.msg_forwarded),
        color = color,
        style = MaterialTheme.typography.labelSmall,
        fontStyle = FontStyle.Italic,
    )
}

/** A line in the middle of the chat: someone changed the theme or disappearing messages. */
@Composable
private fun SystemNote(m: ChatMsg, peerName: String) {
    val who = if (m.mine) stringResource(R.string.msg_you) else peerName
    val text = when (m.sys) {
        "theme" -> stringResource(R.string.msg_sys_theme, who, stringResource(chatThemeOf(m.sysValue).label))
        "disappear" -> {
            // the value is "sent:300000" or "read:300000" (older ones are just the number)
            val parts = m.sysValue.split(":")
            val mode = if (parts.size == 2) parts[0] else "sent"
            val ms = (if (parts.size == 2) parts[1] else parts[0]).toLongOrNull() ?: 0L
            if (ms <= 0L) {
                stringResource(R.string.msg_sys_disappear_off, who)
            } else {
                stringResource(
                    if (mode == "read") R.string.msg_sys_disappear_on_read else R.string.msg_sys_disappear_on_sent,
                    who,
                    durationText(ms),
                )
            }
        }
        else -> ""
    }
    if (text.isNotEmpty()) {
        Text(
            text,
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** What searching inside the chat found, newest first. Tap one to jump to it. */
@Composable
private fun SearchResults(hits: List<SearchHit>, peerName: String, onPick: (Int) -> Unit, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    LazyColumn(
        modifier = modifier.padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (hits.isEmpty()) item { Muted(stringResource(R.string.chat_search_none)) }
        items(hits) { h ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth().clickable { onPick(h.n) },
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Muted((if (h.mine) stringResource(R.string.msg_you) else peerName) + " · " + agoShort(ctx, h.at))
                    Text(h.text, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** The day a time falls on, on this phone's clock, counted from 1970. Two times on the same day give the same number. */
internal fun dayOf(at: Long): Long = (at + TimeZone.getDefault().getOffset(at)) / 86_400_000L

/** The little label between messages when the day changes: Today, Yesterday, or the date. */
@Composable
internal fun DayChip(at: Long) {
    val label = when {
        DateUtils.isToday(at) -> stringResource(R.string.chat_today)
        DateUtils.isToday(at + DateUtils.DAY_IN_MILLIS) -> stringResource(R.string.chat_yesterday)
        else -> DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(at))
    }
    Box(Modifier.fillMaxWidth().padding(vertical = Space.sm), contentAlignment = Alignment.Center) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
    }
}

/** What you are editing or replying to, above the box you write in: a rose line on the side, a title, the words, and a close. */
@Composable
internal fun ComposerNote(icon: ImageVector, title: String, text: String, onClose: () -> Unit) {
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(4.dp).fillMaxHeight().background(MaterialTheme.colorScheme.primary))
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 10.dp).size(18.dp))
            Column(Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 6.dp)) {
                Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (text.isNotBlank()) {
                    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            AppIconButton(Icons.Rounded.Close, null, onClose)
        }
    }
}
