// Screen 13 — Match Result · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.PrimaryButton
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.theme.BizBorder
import com.bizconnect.ui.theme.BizMuted

/** Owns the state: gets it from the ViewModel and passes it down; events go up. */
@Composable
fun MatchResultRoute(
    opportunityId: Long,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    viewModel: MatchResultViewModel = viewModel(
        key = "match_result_$opportunityId",
        factory = MatchResultViewModel.factory(opportunityId)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MatchResultScreen(state = state, onBack = onBack, onContinue = onContinue)
}

/** Stateless: draws what the state says. */
@Composable
fun MatchResultScreen(state: MatchResultUiState, onBack: () -> Unit, onContinue: () -> Unit) {
    Column {
        BizTopBar(title = stringResource(R.string.match_result_match), onBack = onBack)
        val opportunity = state.opportunity
        if (opportunity == null) {
            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
            return@Column
        }

        val percent = opportunity.matchPercent
        val (headline, subtitle) = when {
            percent >= 85 -> R.string.match_result_great_opportunity to R.string.match_result_skills_experience_match_most
            percent >= 70 -> R.string.match_result_good_opportunity to R.string.match_result_skills_match_large_part
            else -> R.string.match_result_opportunity_that_needs_some to R.string.match_result_review_requirements_before_applying
        }

        ScreenColumn(spacing = 12.dp) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                MatchRing(percent)
                Spacer(Modifier.height(16.dp))
                Text(stringResource(headline), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
                Text(stringResource(subtitle), color = BizMuted, textAlign = TextAlign.Center)
            }

            state.parts.forEach { part ->
                BizCard {
                    Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(part.type.label()), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Text(stringResource(part.level()), fontSize = 13.sp, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
                    }
                    ScoreBar(part.score / 100f)
                }
            }

            // Tip card on the soft role colour (BizCard is always white, so it's built here)
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(stringResource(R.string.match_result_tip_stronger_application), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(
                        R.string.match_result_mention_experience_message_attach,
                        opportunity.tags.firstOrNull() ?: opportunity.category
                    ),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            PrimaryButton(stringResource(R.string.match_result_continue_apply), onClick = onContinue)
        }
    }
}

/** Lime ring with the percentage in the middle, as in the prototype. */
@Composable
private fun MatchRing(percent: Int) {
    Box(Modifier.size(180.dp).semantics(mergeDescendants = true) {}, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { percent / 100f },
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.secondary,
            strokeWidth = 16.dp,
            trackColor = BizBorder,
            strokeCap = StrokeCap.Butt
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$percent%", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
            Text(stringResource(R.string.match_result_match_percentage), fontSize = 13.sp, color = BizMuted)
        }
    }
}

@Composable
private fun ScoreBar(fraction: Float) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFF1F5F9))
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.secondary)
        )
    }
}

@StringRes
private fun MatchPartType.label(): Int = when (this) {
    MatchPartType.SKILLS -> R.string.match_result_required_skills
    MatchPartType.EXPERIENCE -> R.string.match_result_experience_level
    MatchPartType.LOCATION -> R.string.match_result_location_work_mode
    MatchPartType.BUDGET -> R.string.match_result_preferred_budget
}

/** The word shown next to the score bar. */
@StringRes
private fun MatchPart.level(): Int = when (type) {
    MatchPartType.LOCATION ->
        if (score == 100) R.string.match_result_matches else R.string.match_result_far_from_city
    MatchPartType.BUDGET -> when {
        score >= 100 -> R.string.match_result_within_preferences
        score >= 70 -> R.string.match_result_close_preferences
        else -> R.string.match_result_below_preferences
    }
    else -> when {
        score >= 100 -> R.string.match_result_full_match
        score >= 85 -> R.string.match_result_excellent_match
        score >= 70 -> R.string.match_result_good_match
        else -> R.string.match_result_partial_match
    }
}
