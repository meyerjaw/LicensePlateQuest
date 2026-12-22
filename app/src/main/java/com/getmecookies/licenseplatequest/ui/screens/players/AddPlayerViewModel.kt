package com.getmecookies.licenseplatequest.ui.screens.players

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.getmecookies.licenseplatequest.data.repository.PlayerRepository
import com.getmecookies.licenseplatequest.domain.duplicatePlayerName
import com.getmecookies.licenseplatequest.domain.model.Player
import com.getmecookies.licenseplatequest.ui.PlayerColors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * State for the full-screen Add Player flow. Kept deliberately small for now — future
 * phases will add more fields here (e.g. avatar, color) without touching the list screen.
 */
/**
 * A typed player-name validation failure. The screen resolves this to a localized string so no
 * user-facing text lives in the ViewModel. A duplicate name is a hint, not an error.
 */
enum class PlayerNameError { BLANK }

data class AddPlayerUiState(
    val name: String = "",
    val error: PlayerNameError? = null,
    val saving: Boolean = false,
    /** Chosen color token; defaults to the first palette color not already used (note #19). */
    val colorToken: String? = null,
    /** Current players, for the duplicate-name hint. */
    val roster: List<Player> = emptyList(),
) {
    /** The existing name this one duplicates, if any. Hidden while saving so it can't match itself. */
    val duplicateName: String?
        get() = if (saving) null else duplicatePlayerName(name, roster)
}

/**
 * ViewModel for [AddPlayerScreen]. Owns name entry, validation, and the save call, then
 * signals completion via [savedPlayerId] (the new player's id). The screen observes this to
 * navigate back and, when launched from the New Trip flow, to report which player was added.
 */
class AddPlayerViewModel(
    private val playerRepository: PlayerRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddPlayerUiState())
    val uiState: StateFlow<AddPlayerUiState> = _uiState.asStateFlow()

    private val _savedPlayerId = MutableStateFlow<UUID?>(null)
    val savedPlayerId: StateFlow<UUID?> = _savedPlayerId.asStateFlow()

    private var colorPicked = false

    init {
        // Default the color to the first one not already used, until the user picks their own.
        viewModelScope.launch {
            playerRepository.observePlayers().collect { players ->
                _uiState.update { it.copy(roster = players) }
                if (!colorPicked) {
                    val token = PlayerColors.firstUnusedToken(players.map { it.color })
                    _uiState.update { it.copy(colorToken = token) }
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, error = null) }
    }

    fun onColorSelected(token: String) {
        colorPicked = true
        _uiState.update { it.copy(colorToken = token) }
    }

    fun onSave() {
        val current = _uiState.value
        if (current.saving) return
        val name = current.name.trim()
        if (name.isBlank()) {
            _uiState.update { it.copy(error = PlayerNameError.BLANK) }
            return
        }
        _uiState.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            val id = playerRepository.addPlayer(name, current.colorToken)
            _savedPlayerId.value = id
        }
    }
}
