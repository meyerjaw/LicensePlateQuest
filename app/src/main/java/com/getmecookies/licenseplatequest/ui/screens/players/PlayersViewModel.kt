package com.getmecookies.licenseplatequest.ui.screens.players

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.getmecookies.licenseplatequest.data.repository.PlayerRepository
import com.getmecookies.licenseplatequest.domain.model.Player
import com.getmecookies.licenseplatequest.domain.model.PlayerListItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Players roster (SPEC section 6). Exposes a single PlayersUiState as a
 * StateFlow and owns the in-place edit/delete flow. Adding a player now lives in
 * AddPlayerScreen, so there's no add-dialog state here. Name validation lives here so the
 * screen stays a thin renderer.
 */
class PlayersViewModel(
    private val playerRepository: PlayerRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayersUiState())
    val uiState: StateFlow<PlayersUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            playerRepository.observePlayersWithStats().collect { players ->
                _uiState.update { it.copy(players = players, loading = false) }
            }
        }
    }

    // --- Dialog open/close -------------------------------------------------

    fun onEditClick(player: Player) {
        _uiState.update {
            it.copy(
                dialog = PlayerDialog.Edit(
                    player = player,
                    name = player.name,
                    colorToken = player.color,
                ),
            )
        }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(dialog = PlayerDialog.None) }
    }

    // --- Swipe-to-delete (playtest note #16) -------------------------------

    /**
     * Commit a swipe-delete. The row's in-place undo window has already elapsed (handled by the
     * shared `SwipeToDeleteRow`), so this just performs the soft-delete; trip history is kept and
     * the observed roster then drops the player.
     */
    fun onSwipeDeleteCommit(player: Player) {
        viewModelScope.launch { playerRepository.deletePlayer(player.id) }
    }

    // --- Text editing ------------------------------------------------------

    fun onDialogNameChange(value: String) {
        _uiState.update { state ->
            when (val dialog = state.dialog) {
                is PlayerDialog.Edit -> state.copy(dialog = dialog.copy(name = value, error = null))
                else -> state
            }
        }
    }

    fun onDialogColorSelected(token: String) {
        _uiState.update { state ->
            when (val dialog = state.dialog) {
                is PlayerDialog.Edit -> state.copy(dialog = dialog.copy(colorToken = token))
                else -> state
            }
        }
    }

    // --- Confirm actions ---------------------------------------------------

    /** Save the edit, asking first if the name was changed to one already taken. */
    fun onConfirmEdit() = saveEdit(allowDuplicate = false)

    fun onSaveDuplicateAnyway() = saveEdit(allowDuplicate = true)

    /** Back to the edit dialog with everything the user typed intact. */
    fun onCancelDuplicate() {
        _uiState.update { state ->
            val edit = state.dialog as? PlayerDialog.Edit ?: return@update state
            state.copy(dialog = edit.copy(confirmDuplicateOf = null))
        }
    }

    private fun saveEdit(allowDuplicate: Boolean) {
        val dialog = _uiState.value.dialog as? PlayerDialog.Edit ?: return
        val error = validate(dialog.name)
        if (error != null) {
            _uiState.update { it.copy(dialog = dialog.copy(error = error)) }
            return
        }
        val duplicateOf = _uiState.value.newDuplicateOf(dialog)
        if (duplicateOf != null && !allowDuplicate) {
            _uiState.update { it.copy(dialog = dialog.copy(confirmDuplicateOf = duplicateOf)) }
            return
        }
        val trimmed = dialog.name.trim()
        viewModelScope.launch {
            playerRepository.renamePlayer(dialog.player.id, trimmed)
            playerRepository.setPlayerColor(dialog.player.id, dialog.colorToken)
            _uiState.update { it.copy(dialog = PlayerDialog.None) }
        }
    }

    private fun validate(name: String): PlayerNameError? =
        if (name.isBlank()) PlayerNameError.BLANK else null
}
