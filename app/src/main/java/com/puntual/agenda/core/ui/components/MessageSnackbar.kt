package com.puntual.agenda.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Snackbar con texto grande y, si hay acción ("Deshacer"), un botón grande debajo. */
@Composable
fun MessageSnackbar(data: SnackbarData) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(data.visuals.message, style = MaterialTheme.typography.bodyLarge)
            data.visuals.actionLabel?.let { label ->
                BigButton(
                    text = label,
                    icon = Icons.Filled.Refresh,
                    onClick = data::performAction,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
