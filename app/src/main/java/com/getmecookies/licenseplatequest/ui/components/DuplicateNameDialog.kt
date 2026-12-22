package com.getmecookies.licenseplatequest.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.getmecookies.licenseplatequest.R

/** Asks before saving a player whose name another player, [existingName], already has (SPEC §6). */
@Composable
fun DuplicateNameDialog(existingName: String, onAddAnyway: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.player_duplicate_title)) },
        text = { Text(stringResource(R.string.player_duplicate_message, existingName)) },
        confirmButton = {
            TextButton(onClick = onAddAnyway) {
                Text(stringResource(R.string.player_duplicate_add_anyway))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
