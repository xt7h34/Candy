package com.candy

import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/** A saved set of stages with a title, shown as a circle on the profile (like Instagram's highlights). */
class Highlight(val id: String, val title: String, val cover: String?, val count: Int)

fun JSONArray?.toHighlights(): List<Highlight> {
    if (this == null) return emptyList()
    val out = ArrayList<Highlight>()
    for (i in 0 until length()) {
        val o = optJSONObject(i) ?: continue
        out.add(Highlight(o.optString("id"), o.optString("title"), o.str("cover"), o.optInt("count")))
    }
    return out
}

private const val HL_TITLE_MAX = 20

/** The row of circles under the profile buttons. Your own row starts with a "New" circle; other people's row is hidden when empty. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HighlightsRow(
    net: Net,
    ownerHash: String,
    mine: Boolean,
    reloadKey: Int,
    onOpen: (String) -> Unit,
    onNew: () -> Unit,
    onEdit: (Highlight) -> Unit,
) {
    var list by remember(ownerHash) { mutableStateOf<List<Highlight>>(emptyList()) }
    LaunchedEffect(ownerHash, reloadKey) {
        val r = net.get("/candy/highlights?hash=" + Uri.encode(bareHash(ownerHash)))
        if (r.ok) list = r.body?.optJSONArray("highlights").toHighlights()
    }
    if (!mine && list.isEmpty()) return
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (mine) {
            item(key = "new") {
                HighlightCircle(net.token, null, stringResource(R.string.hl_new), onClick = onNew, onLongClick = null)
            }
        }
        items(list, key = { it.id }) { h ->
            HighlightCircle(net.token, h.cover, h.title, onClick = { onOpen(h.id) }, onLongClick = if (mine) ({ onEdit(h) }) else null)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HighlightCircle(token: String, cover: String?, title: String, onClick: () -> Unit, onLongClick: (() -> Unit)?) {
    Column(
        Modifier.width(76.dp).combinedClickable(onClick = onClick, onLongClick = onLongClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(72.dp).clip(CircleShape).border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape).padding(4.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            if (cover != null) {
                PostImageFill(cover, token, true, 0, true)
            } else {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(30.dp), tint = MaterialTheme.colorScheme.onSurface)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(title, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

/** Plays one highlight full screen. */
@Composable
fun HighlightViewerDialog(net: Net, id: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Color.Black) {
            StoryViewer(net = net, hash = "", onBack = onDismiss, highlightId = id)
        }
    }
}

/** Create a highlight from your live stages, or change one (title, which stages, delete). */
@Composable
fun HighlightEditorDialog(net: Net, existing: Highlight?, onDismiss: () -> Unit, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var available by remember { mutableStateOf<List<String>>(emptyList()) }
    var current by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val live = net.get("/candy/stories")
        val mineIds = if (live.ok) live.body?.optJSONArray("groups").toStoryGroups().firstOrNull { it.mine }?.items?.map { it.id }.orEmpty() else emptyList()
        var inHighlight: List<String> = emptyList()
        if (existing != null) {
            val h = net.get("/candy/highlight?id=" + Uri.encode(existing.id))
            if (h.ok) {
                val arr = h.body?.optJSONArray("items")
                inHighlight = if (arr == null) emptyList() else (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.optString("id") }
            }
        }
        current = inHighlight.toSet()
        selected = current
        available = (inHighlight + mineIds).distinct()
        loading = false
    }

    fun save() {
        scope.launch {
            busy = true
            error = ""
            val t = title.trim()
            val r = if (existing == null) {
                net.post("/candy/highlight/create", JSONObject().put("title", t).put("ids", JSONArray(selected.toList())))
            } else {
                net.post(
                    "/candy/highlight/edit",
                    JSONObject().put("id", existing.id).put("title", t)
                        .put("add", JSONArray((selected - current).toList()))
                        .put("remove", JSONArray((current - selected).toList())),
                )
            }
            busy = false
            if (r.ok) onDone() else error = r.message(ctx)
        }
    }
    fun delete() {
        val target = existing ?: return
        scope.launch {
            busy = true
            val r = net.post("/candy/highlight/delete", JSONObject().put("id", target.id))
            busy = false
            if (r.ok) onDone() else error = r.message(ctx)
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onDismiss), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.close), modifier = Modifier.size(26.dp))
                    }
                    Text(
                        stringResource(if (existing == null) R.string.hl_new_title else R.string.hl_edit_title),
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f).padding(start = 8.dp),
                    )
                    Button(onClick = { save() }, enabled = !busy && title.isNotBlank() && selected.isNotEmpty()) { Text(stringResource(R.string.save)) }
                }
                Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = title, onValueChange = { title = it.take(HL_TITLE_MAX) }, singleLine = true,
                        label = { Text(stringResource(R.string.hl_name)) }, modifier = Modifier.fillMaxWidth(),
                    )
                    Text(stringResource(R.string.hl_pick), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (!loading && available.isEmpty()) {
                        Text(stringResource(R.string.hl_none), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    for (row in available.chunked(3)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (id in row) {
                                val on = id in selected
                                Box(
                                    Modifier.weight(1f).aspectRatio(0.62f).clip(RoundedCornerShape(12.dp))
                                        .border(if (on) 3.dp else 0.dp, if (on) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(12.dp))
                                        .clickable { selected = if (on) selected - id else selected + id },
                                ) {
                                    PostImageFill(id, net.token, true, 0, true)
                                    if (on) {
                                        Icon(
                                            Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(24.dp).background(Color.White, CircleShape),
                                        )
                                    }
                                }
                            }
                            for (k in 0 until 3 - row.size) Spacer(Modifier.weight(1f))
                        }
                    }
                    ErrorText(error)
                    if (existing != null) {
                        TextButton(onClick = { confirmDelete = true }, enabled = !busy) {
                            Text(stringResource(R.string.hl_delete), color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }

    if (confirmDelete) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.hl_delete)) },
            text = { Text(stringResource(R.string.hl_delete_confirm)) },
            confirmButton = { TextButton(onClick = { confirmDelete = false; delete() }) { Text(stringResource(R.string.hl_delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

/** The highlights of one profile with everything it opens (viewer, create, edit). */
@Composable
fun HighlightsSection(net: Net, ownerHash: String, mine: Boolean, reloadKey: Int) {
    var open by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<Highlight?>(null) }
    var creating by remember { mutableStateOf(false) }
    var tick by remember { mutableStateOf(0) }
    HighlightsRow(net, ownerHash, mine, reloadKey + tick, onOpen = { open = it }, onNew = { creating = true }, onEdit = { editing = it })
    open?.let { id -> HighlightViewerDialog(net, id) { open = null } }
    if (creating) HighlightEditorDialog(net, null, { creating = false }) { creating = false; tick++ }
    editing?.let { hl -> HighlightEditorDialog(net, hl, { editing = null }) { editing = null; tick++ } }
}
