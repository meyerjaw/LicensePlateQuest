package com.getmecookies.licenseplatequest.ui.screens.players

import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.getmecookies.licenseplatequest.data.local.AppDatabase
import com.getmecookies.licenseplatequest.data.repository.PlayerRepository
import com.getmecookies.licenseplatequest.testutil.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** Name entry on Add Player: duplicates get a hint but still save; blanks are refused. */
@RunWith(RobolectricTestRunner::class)
class AddPlayerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var db: AppDatabase
    private lateinit var players: PlayerRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        players = PlayerRepository(db.playerDao(), db.tripPlayerDao(), db.eventLogDao())
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun duplicateName_showsHintWhileTyping_andClearsWhenItNoLongerMatches() {
        runBlocking { players.addPlayer("Sam") }
        val vm = AddPlayerViewModel(players)
        awaitUntil { vm.uiState.value.roster.isNotEmpty() }

        vm.onNameChange("sam ")
        assertEquals("Sam", vm.uiState.value.duplicateName)
        assertNull(vm.uiState.value.error)

        vm.onNameChange("sam b")
        assertNull(vm.uiState.value.duplicateName)
    }

    @Test
    fun duplicateName_savesInOneTap_andTheHintDoesNotMatchTheNewPlayer() {
        runBlocking { players.addPlayer("Sam") }
        val vm = AddPlayerViewModel(players)
        vm.onNameChange("Sam")

        vm.onSave()

        awaitUntil { vm.savedPlayerId.value != null }
        assertEquals(listOf("Sam", "Sam"), roster().map { it.name })
        assertNull(vm.uiState.value.duplicateName)
    }

    @Test
    fun deletedPlayersName_showsNoHint() {
        runBlocking {
            players.deletePlayer(players.addPlayer("Sam"))
            players.addPlayer("Alex")
        }
        val vm = AddPlayerViewModel(players)
        awaitUntil { vm.uiState.value.roster.isNotEmpty() }

        vm.onNameChange("Sam")

        assertNull(vm.uiState.value.duplicateName)
    }

    @Test
    fun blankName_isRefused() {
        val vm = AddPlayerViewModel(players)
        vm.onNameChange("  ")

        vm.onSave()

        assertEquals(PlayerNameError.BLANK, vm.uiState.value.error)
        assertTrue(roster().isEmpty())
    }

    private fun roster() = runBlocking { players.observePlayers().first() }

    private fun awaitUntil(timeoutMs: Long = 5000, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!condition() && System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }
        assertTrue("Condition not met within ${timeoutMs}ms", condition())
    }
}
