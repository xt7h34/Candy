package com.candy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import org.json.JSONObject

private val TAG_SWATCHES = listOf(
    0x3DDC97, 0x58C4FF, 0x9E7BE6, 0xF59AD1, 0xFF6B6B, 0xF5A524, 0xF7D84A, 0x8DB84A, 0xFFFFFF, 0x8B8D98,
)

private const val TAG_MAX = 14
private const val CLASS_MAX = 40
private const val NAME_MAX = 40

/**
 * Edit your profile: photo, name, vibe, banner and the two small extras: a coloured Tag next to the hash
 * and a Class next to the join date. The hash is shown but cannot be changed yet.
 */
@Composable
fun EditProfileDialog(net: Net, data: JSONObject, vibeMax: Int, onDismiss: () -> Unit, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val u = data.toUser()
    var name by remember { mutableStateOf(u.name) }
    var hashText by remember { mutableStateOf(u.hash.removePrefix("#")) }
    val nextHashChange = data.optLong("hashNextChange", 0L)
    val hashLocked = nextHashChange > System.currentTimeMillis()
    var tag by remember { mutableStateOf(u.tagText.orEmpty()) }
    var tagColor by remember { mutableStateOf(u.tagColor) }
    var cls by remember { mutableStateOf(u.cls.orEmpty()) }
    var vibeOpen by remember { mutableStateOf(false) }
    var bannerOpen by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    fun save() {
        scope.launch {
            busy = true
            error = ""
            var ok = true
            val newName = name.trim()
            if (newName.isNotEmpty() && newName != u.name) {
                val r = net.post("/candy/name", JSONObject().put("name", newName))
                if (!r.ok) { ok = false; error = r.message(ctx) }
            }
            val newHash = hashText.trim().removePrefix("#")
            if (ok && !hashLocked && newHash.isNotEmpty() && newHash != u.hash.removePrefix("#")) {
                val r = net.post("/candy/hash", JSONObject().put("hash", newHash))
                if (!r.ok) { ok = false; error = r.message(ctx) }
            }
            if (ok) {
                val meta = JSONObject().put("tag", tag.trim()).put("cls", cls.trim())
                if (tagColor != null) meta.put("tagColor", tagColor) else meta.put("tagColor", JSONObject.NULL)
                val r = net.post("/candy/profile/meta", meta)
                if (!r.ok) { ok = false; error = r.message(ctx) }
            }
            busy = false
            if (ok) {
                onChanged()
                onDismiss()
            }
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
                        stringResource(R.string.prof_edit), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f).padding(start = 8.dp),
                    )
                    Button(onClick = { save() }, enabled = !busy) { Text(stringResource(R.string.save)) }
                }
                Spacer(Modifier.height(8.dp))
                AvatarEditor(net, u.hash, data.optJSONObject("avatar"), onAddStage = null) { onChanged() }
                Spacer(Modifier.height(16.dp))

                Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = name, onValueChange = { name = it.take(NAME_MAX) }, singleLine = true,
                        label = { Text(stringResource(R.string.edit_name)) }, modifier = Modifier.fillMaxWidth(),
                    )
                    // the hash can be changed once every two weeks; capital letters are fine, the bot makes them small
                    Column {
                        OutlinedTextField(
                            value = hashText, onValueChange = { hashText = it.take(30).filter { c -> !c.isWhitespace() } }, singleLine = true,
                            enabled = !hashLocked, prefix = { Text("#") },
                            label = { Text(stringResource(R.string.edit_hash)) },
                            supportingText = {
                                Text(
                                    if (hashLocked) stringResource(R.string.edit_hash_locked, java.text.DateFormat.getDateInstance().format(java.util.Date(nextHashChange)))
                                    else stringResource(R.string.edit_hash_note),
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        val t = tag.trim()
                        if (t.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            TagPill(t, tagColor)
                        }
                    }

                    EditRow(stringResource(R.string.edit_vibe), u.vibe ?: stringResource(R.string.prof_no_vibe)) { vibeOpen = true }
                    EditRow(stringResource(R.string.edit_banner), stringResource(if (u.banner > 0L) R.string.edit_banner_set else R.string.edit_banner_none)) { bannerOpen = true }

                    // Tag: a small coloured word to the right of the hash
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tag, onValueChange = { tag = it.take(TAG_MAX) }, singleLine = true,
                            label = { Text(stringResource(R.string.edit_tag)) },
                            supportingText = { Text(stringResource(R.string.edit_tag_hint)) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(32.dp).clip(CircleShape).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape).clickable { tagColor = null },
                                contentAlignment = Alignment.Center,
                            ) { Box(Modifier.size(14.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)) }
                            for (c in TAG_SWATCHES) {
                                Box(
                                    Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF000000.toInt() or c))
                                        .border(if (tagColor == c) 3.dp else 1.dp, if (tagColor == c) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                        .clickable { tagColor = c },
                                )
                            }
                        }
                    }

                    // Class: next to the join date
                    OutlinedTextField(
                        value = cls, onValueChange = { cls = it.take(CLASS_MAX) }, singleLine = true,
                        label = { Text(stringResource(R.string.edit_class)) },
                        supportingText = { Text(stringResource(R.string.edit_class_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ErrorText(error)
                }
                Spacer(Modifier.height(LocalBarInset.current + 32.dp))
            }
        }
    }

    if (vibeOpen) {
        VibeDialog(
            initial = u.vibe.orEmpty(),
            max = vibeMax,
            onSave = { text ->
                scope.launch {
                    val r = net.post("/candy/vibe", JSONObject().put("text", text))
                    vibeOpen = false
                    if (r.ok) onChanged() else error = r.message(ctx)
                }
            },
            onClear = {
                scope.launch {
                    val r = net.post("/candy/vibe/clear")
                    vibeOpen = false
                    if (r.ok) onChanged() else error = r.message(ctx)
                }
            },
            onDismiss = { vibeOpen = false },
        )
    }
    if (bannerOpen) {
        BannerEditorDialog(
            net = net, myHash = u.hash, hasBanner = u.banner > 0L,
            onDismiss = { bannerOpen = false },
            onChanged = { bannerOpen = false; onChanged() },
        )
    }
}

@Composable
private fun EditRow(title: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
