// Screen 17 — Saved Opportunities · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.ui.components.OpportunityCard
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.theme.BizMuted

/** Owns the state: the saved list comes from the ViewModel (Room). */
@Composable
fun SavedOpportunitiesRoute(
    onOpenOpportunity: (Long) -> Unit,
    viewModel: SavedOpportunitiesViewModel = viewModel(factory = SavedOpportunitiesViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SavedOpportunitiesScreen(state = state, onEvent = viewModel::onEvent, onOpenOpportunity = onOpenOpportunity)
}

/** Stateless: draws what the state says. */
@Composable
fun SavedOpportunitiesScreen(
    state: SavedOpportunitiesUiState,
    onEvent: (SavedOpportunitiesEvent) -> Unit,
    onOpenOpportunity: (Long) -> Unit
) {
    ScreenColumn {
        Text(stringResource(R.string.saved_opportunities_saved_opportunities), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.saved_opportunities_come_back_apply_at), color = BizMuted)

        if (state.lastRemovedId != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.saved_opportunities_opportunity_removed_from_saved),
                    color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { onEvent(SavedOpportunitiesEvent.UndoRemove) }) {
                    Text(
                        stringResource(R.string.saved_opportunities_undo),
                        color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (!state.isLoading && state.opportunities.isEmpty()) {
            EmptyState(
                Icons.Outlined.BookmarkBorder,
                stringResource(R.string.saved_opportunities_no_saved_opportunities),
                stringResource(R.string.saved_opportunities_tap_bookmark_any_opportunity)
            )
        }
        state.opportunities.forEach { o ->
            OpportunityCard(
                o,
                saved = true,
                onToggleSave = { onEvent(SavedOpportunitiesEvent.Remove(o.id)) },
                onClick = { onOpenOpportunity(o.id) }
            )
        }
    }
}
