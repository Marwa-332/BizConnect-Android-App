// Screen 17 — Saved Opportunities (ViewModel) · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.Opportunity
import com.bizconnect.domain.repository.OpportunityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SavedOpportunitiesUiState(
    val isLoading: Boolean = true,
    val opportunities: List<Opportunity> = emptyList(),
    val lastRemovedId: Long? = null // while set, the screen shows the "Undo" bar
)

sealed interface SavedOpportunitiesEvent {
    data class Remove(val opportunityId: Long) : SavedOpportunitiesEvent
    data object UndoRemove : SavedOpportunitiesEvent
}

class SavedOpportunitiesViewModel(private val opportunities: OpportunityRepository) : ViewModel() {

    private val lastRemovedId = MutableStateFlow<Long?>(null)

    // The saved list comes from Room, so it also updates when another screen saves an opportunity.
    val uiState: StateFlow<SavedOpportunitiesUiState> = combine(
        opportunities.observeSaved(),
        lastRemovedId
    ) { saved, removed ->
        SavedOpportunitiesUiState(isLoading = false, opportunities = saved, lastRemovedId = removed)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedOpportunitiesUiState())

    fun onEvent(event: SavedOpportunitiesEvent) {
        when (event) {
            is SavedOpportunitiesEvent.Remove -> {
                lastRemovedId.value = event.opportunityId
                viewModelScope.launch { opportunities.toggleSaved(event.opportunityId) }
            }
            SavedOpportunitiesEvent.UndoRemove -> {
                val id = lastRemovedId.value ?: return
                lastRemovedId.value = null
                viewModelScope.launch { opportunities.toggleSaved(id) } // saves it again
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { SavedOpportunitiesViewModel(bizConnectContainer().opportunityRepository) }
        }
    }
}
