package com.candy

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * "New message": search a person by name or #hash, start a group (soon) or talk to Candy,
 * and below it the people you follow, with Candy first.
 */
@Composable
fun NewMessageScreen(net: Net, onBack: () -> Unit, onOpenChat: (String) -> Unit, onOpenAi: () -> Unit) {
    BackHandler { onBack() }
    var query by remember { mutableStateOf("") }
    var following by remember { mutableStateOf<List<CUser>>(emptyList()) }
    var found by remember { mutableStateOf<List<CUser>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val focus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        val r = net.get("/candy/following")
        if (r.ok) following = r.body?.optJSONArray("users").toUsers()
        loading = false
    }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    // a hash (or name) typed in the box is also looked up on the server, after a short pause
    LaunchedEffect(query) {
        found = emptyList()
        val q = query.trim()
        if (q.length < 2) return@LaunchedEffect
        delay(350)
        val r = net.get("/candy/search?q=" + Uri.encode(q))
        if (r.ok) found = r.body?.optJSONArray("results").toUsers()
    }

    val q = query.trim().removePrefix("#").lowercase()
    val matches = if (q.isEmpty()) emptyList() else {
        (following.filter { it.name.lowercase().contains(q) || it.hash.lowercase().contains(q) } + found)
            .distinctBy { it.hash }
            .filter { !it.isMe }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIconButton(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.back), onBack)
            Text(stringResource(R.string.new_message), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 12.dp))
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.new_to), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(16.dp))
            BasicTextField(
                value = query, onValueChange = { query = it.take(60) }, singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.weight(1f).focusRequester(focus),
                decorationBox = { inner ->
                    Box {
                        if (query.isEmpty()) Text(stringResource(R.string.new_search), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        inner()
                    }
                },
            )
        }
        LazyColumn(contentPadding = PaddingValues(bottom = LocalBarInset.current + 16.dp), modifier = Modifier.fillMaxSize()) {
            if (q.isEmpty()) {
                item { NewMessageAction(Icons.Rounded.Group, stringResource(R.string.new_group), stringResource(R.string.new_group_soon), null) }
                item { NewMessageAction(Icons.Rounded.AutoAwesome, stringResource(R.string.new_ai), null, onOpenAi) }
                item {
                    Text(
                        stringResource(R.string.new_suggested), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 6.dp),
                    )
                }
                item {
                    Row(
                        Modifier.fillMaxWidth().clickable(onClick = onOpenAi).padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        AiAvatar(52.dp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(stringResource(R.string.ai_name), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            AiBadge()
                        }
                    }
                }
                items(following.filter { !it.isMe }, key = { it.hash }) { u -> PersonRow(net, u, onOpenChat) }
            } else {
                items(matches, key = { it.hash }) { u -> PersonRow(net, u, onOpenChat) }
                if (matches.isEmpty() && !loading) {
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
}

@Composable
private fun NewMessageAction(icon: ImageVector, title: String, subtitle: String?, onClick: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.size(52.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(26.dp), tint = if (onClick != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (onClick != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PersonRow(net: Net, u: CUser, onOpenChat: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onOpenChat(u.hash) }.padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Avatar(u.hash, net.token, 52.dp)
        Column(Modifier.weight(1f)) {
            NameWithBadge(u.name.ifBlank { u.hash }, u.verified, MaterialTheme.typography.titleMedium, FontWeight.Bold, u.badge)
            Text(
                "#" + u.hash.removePrefix("#"), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
