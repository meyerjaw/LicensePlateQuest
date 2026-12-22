package com.getmecookies.licenseplatequest.domain

import com.getmecookies.licenseplatequest.domain.model.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.UUID

/** The duplicate-name rule behind the hint on the player screens (SPEC §10). */
class PlayerNamesTest {

    private val sam = Player(UUID.randomUUID(), "Sam")
    private val roster = listOf(sam, Player(UUID.randomUUID(), "Zoë"))

    @Test
    fun matchesIgnoringCaseAndSurroundingSpaces() {
        assertEquals("Sam", duplicatePlayerName("  sAM ", roster))
        assertEquals("Zoë", duplicatePlayerName("ZOË", roster))
    }

    @Test
    fun noMatch_forOtherPartialOrBlankNames() {
        assertNull(duplicatePlayerName("Sa", roster))
        assertNull(duplicatePlayerName("Sam B.", roster))
        assertNull(duplicatePlayerName("   ", roster))
    }

    @Test
    fun excludedPlayer_doesNotMatchItself_butAnotherWithTheSameNameDoes() {
        assertNull(duplicatePlayerName("Sam", roster, excludeId = sam.id))
        val withTwin = roster + Player(UUID.randomUUID(), "Sam")
        assertEquals("Sam", duplicatePlayerName("Sam", withTwin, excludeId = sam.id))
    }
}
