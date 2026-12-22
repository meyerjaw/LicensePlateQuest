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

/** Name entry on Add Player: duplicates are confirmed first; blanks are refused. */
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
    fun duplicateName_asksBeforeSaving_andCancelKeepsTheDraft() {
        val vm = viewModelWithRoster("Sam")
        vm.onNameChange("sam ")

        vm.onSave()
        assertEquals("Sam", vm.uiState.value.confirmDuplicateOf)

        vm.onCancelDuplicate()
        assertNull(vm.uiState.value.confirmDuplicateOf)
        assertEquals("sam ", vm.uiState.value.name)
        assertEquals(listOf("Sam"), roster().map { it.name })
    }

    @Test
    fun duplicateName_addAnyway_saves() {
        val vm = viewModelWithRoster("Sam")
        vm.onNameChange("Sam")
        vm.onSave()

        vm.onAddDuplicateAnyway()

        awaitUntil { vm.savedPlayerId.value != null }
        assertNull(vm.uiState.value.confirmDuplicateOf)
        assertEquals(listOf("Sam", "Sam"), roster().map { it.name })
    }

    @Test
    fun deletedPlayersName_savesWithoutAsking() {
        runBlocking { players.deletePlayer(players.addPlayer("Sam")) }
        val vm = viewModelWithRoster("Alex")
        vm.onNameChange("Sam")

        vm.onSave()

        assertNull(vm.uiState.value.confirmDuplicateOf)
        awaitUntil { vm.savedPlayerId.value != null }
    }

    @Test
    fun blankName_isRefused() {
        val vm = AddPlayerViewModel(players)
        vm.onNameChange("  ")

        vm.onSave()

        assertEquals(PlayerNameError.BLANK, vm.uiState.value.error)
        assertTrue(roster().isEmpty())
    }

    private fun viewModelWithRoster(name: String): AddPlayerViewModel {
        runBlocking { players.addPlayer(name) }
        val vm = AddPlayerViewModel(players)
        awaitUntil { vm.uiState.value.roster.isNotEmpty() }
        return vm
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
