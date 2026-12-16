package com.candy

import org.json.JSONArray
import org.json.JSONObject

/** org.json gives the text "null" for a JSON null, so we check for it ourselves. */
fun JSONObject.str(key: String): String? = if (isNull(key)) null else optString(key).takeIf { it.isNotBlank() }

/** A person, as the bot shows them to others. Never has a phone number. */
class CUser(
    val name: String,
    val hash: String,
    val vibe: String?,
    val joinDate: String?,
    val followers: Int,
    val following: Int,
    val isMe: Boolean,
    val followedByMe: Boolean,
    val followsMe: Boolean,
    val posts: Int = 0,
    val verified: Boolean = false,
    val badge: Badge? = null,
    val isPrivate: Boolean = false,
    val requestedByMe: Boolean = false,
    val locked: Boolean = false,
    val blockedByMe: Boolean = false,
    /** Version (time) of the person's banner picture, 0 = none. */
    val banner: Long = 0L,
    /** The small coloured word next to the hash (null = none) and the person's class, shown next to the join date. */
    val tagText: String? = null,
    val tagColor: Int? = null,
    val cls: String? = null,
)

fun JSONObject.toUser() = CUser(
    name = optString("name"),
    hash = optString("hash"),
    vibe = str("vibe"),
    joinDate = str("joinDate"),
    followers = optInt("followers"),
    following = optInt("following"),
    isMe = optBoolean("isMe"),
    followedByMe = optBoolean("followedByMe"),
    followsMe = optBoolean("followsMe"),
    posts = optInt("posts"),
    verified = optBoolean("verified"),
    badge = optJSONObject("badge").toBadge(),
    isPrivate = optBoolean("isPrivate"),
    requestedByMe = optBoolean("requestedByMe"),
    locked = optBoolean("locked"),
    blockedByMe = optBoolean("blockedByMe"),
    banner = optLong("banner"),
    tagText = optJSONObject("tag")?.optString("text")?.ifBlank { null },
    tagColor = optJSONObject("tag")?.let { if (it.has("color") && !it.isNull("color")) it.optInt("color") else null },
    cls = str("cls"),
)

fun JSONArray?.toUsers(): List<CUser> {
    if (this == null) return emptyList()
    val out = ArrayList<CUser>()
    for (i in 0 until length()) optJSONObject(i)?.let { out.add(it.toUser()) }
    return out
}

/** A short text that disappears after 24 hours. [ownerHash] is empty on a person's own profile. */
class Drift(
    val text: String,
    val postedAt: Long,
    val expiresAt: Long,
    val inBubble: Boolean,
    val ownerName: String,
    val ownerHash: String,
    val style: DriftStyle = DriftStyle(),
) {
    /** A sticker-only drift is stored with a placeholder text; it is never shown. */
    val shownText: String get() = if (style.sticker.isNotEmpty() && text == "🖼") "" else text
}

/** How a drift looks: its shape (see Drifts.kt), an optional colour (RGB, null = the shape's own), a corner emoji and a sticker. */
class DriftStyle(
    val shape: String = "thought",
    val color: Int? = null,
    val emoji: String = "",
    val sticker: String = "",
)

fun JSONObject?.toDriftStyle(): DriftStyle {
    if (this == null) return DriftStyle()
    return DriftStyle(
        shape = optString("shape").ifBlank { "thought" },
        color = if (has("color") && !isNull("color")) optInt("color") else null,
        emoji = if (isNull("emoji")) "" else optString("emoji"),
        sticker = if (isNull("sticker")) "" else optString("sticker"),
    )
}

fun JSONArray?.toDrifts(): List<Drift> {
    if (this == null) return emptyList()
    val out = ArrayList<Drift>()
    for (i in 0 until length()) {
        val o = optJSONObject(i) ?: continue
        val owner = o.optJSONObject("owner")
        out.add(
            Drift(
                text = o.optString("text"),
                postedAt = o.optLong("postedAt"),
                expiresAt = o.optLong("expiresAt"),
                inBubble = o.optString("audience") == "bubble",
                ownerName = owner?.optString("name").orEmpty(),
                ownerHash = owner?.optString("hash").orEmpty(),
                style = o.optJSONObject("style").toDriftStyle(),
            ),
        )
    }
    return out
}

/** The hash the way the bot wants it in a request: no #. */
fun bareHash(h: String): String = h.trim().removePrefix("#")

class Member(val name: String, val hash: String)

class Bubble(val name: String, val members: List<Member>)

fun JSONArray?.toBubbles(): List<Bubble> {
    if (this == null) return emptyList()
    val out = ArrayList<Bubble>()
    for (i in 0 until length()) {
        val o = optJSONObject(i) ?: continue
        val people = ArrayList<Member>()
        val arr = o.optJSONArray("members")
        if (arr != null) {
            for (j in 0 until arr.length()) {
                val p = arr.optJSONObject(j) ?: continue
                people.add(Member(p.optString("name"), p.optString("hash")))
            }
        }
        out.add(Bubble(o.optString("name"), people))
    }
    return out
}

/** A photo post. */
class Post(
    val id: String,
    val caption: String,
    val at: Long,
    val w: Int,
    val h: Int,
    val hasImage: Boolean,
    val kind: String,
    val views: Int,
    val likes: Int,
    val liked: Boolean,
    val comments: Int,
    val mine: Boolean,
    val ownerVerified: Boolean = false,
    val ownerBadge: Badge? = null,
    val location: String? = null,
    val count: Int = 0,
    val sizes: List<Float> = emptyList(),
    val ownerName: String,
    val ownerHash: String,
    val saved: Boolean = false,
)

fun JSONObject.toPost(): Post {
    val owner = optJSONObject("owner")
    return Post(
        id = optString("id"),
        caption = optString("caption"),
        at = optLong("at"),
        w = optInt("w"),
        h = optInt("h"),
        hasImage = optBoolean("hasImage", optInt("w") > 0),
        kind = optString("kind", "track"),
        views = optInt("views"),
        likes = optInt("likes"),
        liked = optBoolean("liked"),
        comments = optInt("comments"),
        mine = optBoolean("mine"),
        ownerVerified = owner?.optBoolean("verified") == true,
        ownerBadge = owner?.optJSONObject("badge").toBadge(),
        location = if (isNull("location")) null else optString("location").ifEmpty { null },
        count = optInt("count"),
        sizes = aspectsOf(optJSONArray("images")),
        ownerName = owner?.optString("name").orEmpty(),
        ownerHash = owner?.optString("hash").orEmpty(),
        saved = optBoolean("saved"),
    )
}

fun JSONArray?.toPosts(): List<Post> {
    if (this == null) return emptyList()
    val out = ArrayList<Post>()
    for (i in 0 until length()) optJSONObject(i)?.let { out.add(it.toPost()) }
    return out
}

class Comment(
    val id: String,
    val text: String,
    val at: Long,
    val canDelete: Boolean,
    val ownerVerified: Boolean = false,
    val ownerBadge: Badge? = null,
    val ownerName: String,
    val ownerHash: String,
)

fun JSONArray?.toComments(): List<Comment> {
    if (this == null) return emptyList()
    val out = ArrayList<Comment>()
    for (i in 0 until length()) {
        val o = optJSONObject(i) ?: continue
        val owner = o.optJSONObject("owner")
        out.add(
            Comment(
                id = o.optString("id"),
                text = o.optString("text"),
                at = o.optLong("at"),
                canDelete = o.optBoolean("canDelete"),
                ownerVerified = owner?.optBoolean("verified") == true,
                ownerBadge = owner?.optJSONObject("badge").toBadge(),
                ownerName = owner?.optString("name").orEmpty(),
                ownerHash = owner?.optString("hash").orEmpty(),
            ),
        )
    }
    return out
}

/** A piece of text written on top of a stage. [x] and [y] are fractions of the screen, [c] a colour and [s] a size. */
data class Overlay(val t: String, val x: Float, val y: Float, val c: Int, val s: Int)

fun JSONArray?.toOverlays(): List<Overlay> {
    if (this == null) return emptyList()
    val out = ArrayList<Overlay>()
    for (i in 0 until length()) {
        val o = optJSONObject(i) ?: continue
        out.add(Overlay(o.optString("t"), o.optDouble("x").toFloat(), o.optDouble("y").toFloat(), o.optInt("c"), o.optInt("s")))
    }
    return out
}

/** One picture or video in a stage. */
class StoryItem(
    val id: String,
    val at: Long,
    val exp: Long,
    val caption: String,
    val seen: Boolean,
    val views: Int,
    val kind: String,
    val overlays: List<Overlay>,
)

/** All the live stories of one person. */
class StoryGroup(
    val ownerName: String,
    val ownerHash: String,
    val mine: Boolean,
    val allSeen: Boolean,
    val items: List<StoryItem>,
    val ownerVerified: Boolean = false,
    val ownerBadge: Badge? = null,
)

fun JSONArray?.toStoryGroups(): List<StoryGroup> {
    if (this == null) return emptyList()
    val out = ArrayList<StoryGroup>()
    for (i in 0 until length()) {
        val o = optJSONObject(i) ?: continue
        val owner = o.optJSONObject("owner")
        val items = ArrayList<StoryItem>()
        val arr = o.optJSONArray("items")
        if (arr != null) {
            for (j in 0 until arr.length()) {
                val s = arr.optJSONObject(j) ?: continue
                items.add(
                    StoryItem(
                        id = s.optString("id"),
                        at = s.optLong("at"),
                        exp = s.optLong("exp"),
                        caption = s.optString("caption"),
                        seen = s.optBoolean("seen"),
                        views = s.optInt("views"),
                        kind = s.optString("kind", "photo"),
                        overlays = s.optJSONArray("overlays").toOverlays(),
                    ),
                )
            }
        }
        if (items.isEmpty()) continue
        out.add(
            StoryGroup(
                ownerName = owner?.optString("name").orEmpty(),
                ownerHash = owner?.optString("hash").orEmpty(),
                mine = o.optBoolean("mine"),
                allSeen = o.optBoolean("allSeen"),
                items = items,
                ownerVerified = owner?.optBoolean("verified") == true,
                ownerBadge = owner?.optJSONObject("badge").toBadge(),
            ),
        )
    }
    return out
}

/** A Flow with one person: you send each other a loop every day to keep the streak. */
class FlowInfo(
    val peerName: String,
    val peerHash: String,
    val status: String,
    val incoming: Boolean,
    val streak: Int,
    val best: Int,
    val iSent: Boolean,
    val theySent: Boolean,
    val doneToday: Boolean,
    val atRisk: Boolean,
    val msLeft: Long,
)

fun JSONObject.toFlow(): FlowInfo {
    val peer = optJSONObject("peer")
    return FlowInfo(
        peerName = peer?.optString("name").orEmpty(),
        peerHash = peer?.optString("hash").orEmpty(),
        status = optString("status"),
        incoming = optBoolean("incoming"),
        streak = optInt("streak"),
        best = optInt("best"),
        iSent = optBoolean("iSent"),
        theySent = optBoolean("theySent"),
        doneToday = optBoolean("doneToday"),
        atRisk = optBoolean("atRisk"),
        msLeft = optLong("msLeft"),
    )
}

fun JSONArray?.toFlows(): List<FlowInfo> {
    if (this == null) return emptyList()
    val out = ArrayList<FlowInfo>()
    for (i in 0 until length()) optJSONObject(i)?.let { out.add(it.toFlow()) }
    return out
}

/** A Flare you received and have not opened yet. */
class FlareItem(
    val id: String,
    val fromName: String,
    val fromHash: String,
    val kind: String,
    val overlays: List<Overlay>,
    val fromVerified: Boolean = false,
    val fromBadge: Badge? = null,
)

/** A friend you exchange Flares with: the streak, today's state, and how many are waiting for you. */
class FlareFriend(
    val name: String,
    val hash: String,
    val streak: Int,
    val iSent: Boolean,
    val theySent: Boolean,
    val atRisk: Boolean,
    val msLeft: Long,
    val unopened: Int,
    val verified: Boolean = false,
    val badge: Badge? = null,
)

fun JSONObject.toFlareItem(): FlareItem {
    val from = optJSONObject("from")
    return FlareItem(
        id = optString("id"),
        fromName = from?.optString("name").orEmpty(),
        fromHash = from?.optString("hash").orEmpty(),
        kind = optString("kind", "photo"),
        overlays = optJSONArray("overlays").toOverlays(),
        fromVerified = from?.optBoolean("verified") == true,
        fromBadge = from?.optJSONObject("badge").toBadge(),
    )
}

fun JSONArray?.toFlareItems(): List<FlareItem> {
    if (this == null) return emptyList()
    val out = ArrayList<FlareItem>()
    for (i in 0 until length()) optJSONObject(i)?.let { out.add(it.toFlareItem()) }
    return out
}

fun JSONArray?.toFlareFriends(): List<FlareFriend> {
    if (this == null) return emptyList()
    val out = ArrayList<FlareFriend>()
    for (i in 0 until length()) {
        val o = optJSONObject(i) ?: continue
        val p = o.optJSONObject("peer")
        out.add(
            FlareFriend(
                name = p?.optString("name").orEmpty(),
                hash = p?.optString("hash").orEmpty(),
                streak = o.optInt("streak"),
                iSent = o.optBoolean("iSent"),
                theySent = o.optBoolean("theySent"),
                atRisk = o.optBoolean("atRisk"),
                msLeft = o.optLong("msLeft"),
                unopened = o.optInt("unopened"),
                verified = p?.optBoolean("verified") == true,
                badge = p?.optJSONObject("badge").toBadge(),
            ),
        )
    }
    return out
}

private fun aspectsOf(arr: JSONArray?): List<Float> {
    if (arr == null) return emptyList()
    val out = ArrayList<Float>()
    for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        val w = o.optInt("w")
        val h = o.optInt("h")
        if (w > 0 && h > 0) out.add(w.toFloat() / h.toFloat())
    }
    return out
}

/** How many pictures a track has (0 for a track with words only). */
val Post.imageCount: Int get() = maxOf(count, if (hasImage) 1 else 0)
