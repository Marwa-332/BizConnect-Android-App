// Screen 13 — Match Result (ViewModel) · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.Opportunity
import com.bizconnect.domain.repository.OpportunityRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class MatchPartType { SKILLS, EXPERIENCE, LOCATION, BUDGET }

/** One row of the match breakdown: which part and its score 0–100. */
data class MatchPart(val type: MatchPartType, val score: Int)

data class MatchResultUiState(
    val isLoading: Boolean = true,
    val opportunity: Opportunity? = null,
    val parts: List<MatchPart> = emptyList()
)

class MatchResultViewModel(
    opportunityId: Long,
    opportunities: OpportunityRepository
) : ViewModel() {

    // The repository sends a new value whenever the opportunity changes in Room.
    val uiState: StateFlow<MatchResultUiState> = opportunities.observeOpportunity(opportunityId)
        .map { opportunity ->
            MatchResultUiState(
                isLoading = false,
                opportunity = opportunity,
                parts = opportunity?.let(::matchParts).orEmpty()
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MatchResultUiState())

    companion object {
        fun factory(opportunityId: Long) = viewModelFactory {
            initializer { MatchResultViewModel(opportunityId, bizConnectContainer().opportunityRepository) }
        }
    }
}

// Places stored in the database (data values, not screen text).
private val PROVIDER_PLACES = listOf("عن بُعد", "هجين", "الدمام")

/** Splits the overall match into four parts that average to matchPercent. */
private fun matchParts(o: Opportunity): List<MatchPart> {
    val skills = (o.matchPercent + 6).coerceAtMost(100)
    val experience = (o.matchPercent - 4).coerceIn(0, 100)
    val location = if (o.place in PROVIDER_PLACES) 100 else 70
    val budget = (o.matchPercent * 4 - skills - experience - location).coerceIn(40, 100)
    return listOf(
        MatchPart(MatchPartType.SKILLS, skills),
        MatchPart(MatchPartType.EXPERIENCE, experience),
        MatchPart(MatchPartType.LOCATION, location),
        MatchPart(MatchPartType.BUDGET, budget)
    )
}
