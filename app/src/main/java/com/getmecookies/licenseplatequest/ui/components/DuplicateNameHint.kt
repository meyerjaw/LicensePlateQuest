package com.getmecookies.licenseplatequest.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.getmecookies.licenseplatequest.R

/**
 * Supporting text for a player-name field when [name] is already taken. A hint rather than an error:
 * saving still works. The live region has screen readers announce it when it appears.
 */
@Composable
fun DuplicateNameHint(name: String) {
    Text(
        text = stringResource(R.string.player_name_duplicate, name),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}
