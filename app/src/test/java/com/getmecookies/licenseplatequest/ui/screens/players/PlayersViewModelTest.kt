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

/** The roster edit dialog: new duplicates are confirmed first; blanks are refused. */
@RunWith(RobolectricTestRunner::class)
class PlayersViewModelTest {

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
    fun edit_toAnotherPlayersName_asksBeforeSaving_andCancelKeepsTheEdit() {
        val vm = viewModelEditing("Alex", others = listOf("Sam"))
        vm.onDialogNameChange("SAM")

        vm.onConfirmEdit()
        assertEquals("Sam", editDialog(vm).confirmDuplicateOf)

        vm.onCancelDuplicate()
        assertNull(editDialog(vm).confirmDuplicateOf)
        assertEquals("SAM", editDialog(vm).name)
        assertEquals(listOf("Alex", "Sam"), roster().map { it.name })
    }

    @Test
    fun edit_toAnotherPlayersName_addAnyway_saves() {
        val vm = viewModelEditing("Alex", others = listOf("Sam"))
        vm.onDialogNameChange("Sam")
        vm.onConfirmEdit()

        vm.onSaveDuplicateAnyway()

        awaitUntil { vm.uiState.value.dialog == PlayerDialog.None }
        assertEquals(listOf("Sam", "Sam"), roster().map { it.name })
    }

    /** Duplicates made in onboarding used to be impossible to edit until one was renamed. */
    @Test
    fun edit_colorOnly_doesNotAsk_whenTheNameIsAlreadyDuplicated() {
        val vm = viewModelEditing("Sam", others = listOf("Sam"))
        val id = editDialog(vm).player.id
        vm.onDialogColorSelected("teal")

        vm.onConfirmEdit()

        awaitUntil { vm.uiState.value.dialog == PlayerDialog.None }
        assertEquals("teal", roster().first { it.id == id }.color)
    }

    @Test
    fun edit_refusesABlankName() {
        val vm = viewModelEditing("Alex", others = emptyList())
        vm.onDialogNameChange(" ")

        vm.onConfirmEdit()

        assertEquals(PlayerNameError.BLANK, editDialog(vm).error)
        assertEquals(listOf("Alex"), roster().map { it.name })
    }

    private fun editDialog(vm: PlayersViewModel) = vm.uiState.value.dialog as PlayerDialog.Edit

    /** A ViewModel with the edit dialog open on a new player called [name]. */
    private fun viewModelEditing(name: String, others: List<String>): PlayersViewModel {
        val id = runBlocking {
            others.forEach { players.addPlayer(it) }
            players.addPlayer(name)
        }
        val vm = PlayersViewModel(players)
        awaitUntil { vm.uiState.value.players.size == others.size + 1 }
        vm.onEditClick(vm.uiState.value.players.first { it.player.id == id }.player)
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
