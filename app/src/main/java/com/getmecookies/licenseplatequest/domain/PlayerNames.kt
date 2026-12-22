package com.getmecookies.licenseplatequest.domain

import com.getmecookies.licenseplatequest.domain.model.Player
import java.util.UUID

/**
 * The name of a player in [roster] that [name] duplicates, or null if there isn't one. Ignores case
 * and surrounding spaces. [excludeId] is the player being edited, whose own name doesn't count.
 *
 * Duplicates are allowed (SPEC §10); screens use this to show a hint, never to block saving.
 */
fun duplicatePlayerName(name: String, roster: List<Player>, excludeId: UUID? = null): String? {
    val typed = name.trim()
    if (typed.isEmpty()) return null
    return roster.firstOrNull { it.id != excludeId && it.name.trim().equals(typed, ignoreCase = true) }
        ?.name
}
