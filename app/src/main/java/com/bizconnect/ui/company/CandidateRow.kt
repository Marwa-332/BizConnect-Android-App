// Shared row used by Company screens 33 & 36 · Owner: Haiat Bahawi
package com.bizconnect.ui.company

import com.bizconnect.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bizconnect.domain.model.Candidate
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.MatchBadge
import com.bizconnect.ui.components.StatusBadge
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusError
import com.bizconnect.ui.theme.StatusInfo

@Composable
fun CandidateRow(
    c: Candidate,
    onClick: () -> Unit,
    showActions: Boolean = false,
    status: String = "قيد المراجعة",
    onReview: () -> Unit = {},
    onInvite: () -> Unit = {},
    onReject: () -> Unit = {},
    opportunityTitle: String? = null
) {
    BizCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFEEF5D8), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = Color(0xFF713F2C),
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = c.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.candidate_row_years_experience, c.title, c.experienceYears.toString()),
                    fontSize = 12.sp,
                    color = BizMuted
                )

                if (!opportunityTitle.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.candidate_row_opportunity, opportunityTitle),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            when (status) {
                "تمت الدعوة لمقابلة" -> StatusBadge(stringResource(R.string.candidate_row_invited), StatusInfo)
                "مرفوض" -> StatusBadge(stringResource(R.string.candidate_row_rejected), StatusError)
                else -> MatchBadge(c.matchPercent)
            }
        }

        if (showActions) {
            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onReview,
                    modifier = Modifier.weight(1.2f).height(40.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.candidate_row_review_files),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (status == "قيد المراجعة") {
                    Button(
                        onClick = onInvite,
                        modifier = Modifier.weight(1.2f).height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.candidate_row_invite_interview),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = onReject,
                        modifier = Modifier.weight(0.8f).height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFF0F0),
                            contentColor = StatusError
                        )
                    ) {
                        Text(stringResource(R.string.candidate_row_reject), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.weight(2f).height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            disabledContainerColor = Color(0xFFF1F5F9),
                            disabledContentColor = BizMuted
                        )
                    ) {
                        val statusLabel = when (status) {
                            "تمت الدعوة لمقابلة" -> stringResource(R.string.candidates_invited_interview)
                            "مرفوض" -> stringResource(R.string.candidates_rejected)
                            "تم القبول" -> stringResource(R.string.candidate_row_accepted)
                            else -> status
                        }
                        Text(statusLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}