
// Screen 06 — Account Type Selection · Owner: Rania Alotaibi
package com.bizconnect.ui.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bizconnect.R
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.IconAvatar
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.Role

@Composable
fun AccountTypeScreen(
    onBack: () -> Unit,
    onSelect: (Role) -> Unit
) {
    Column {
        BizTopBar(title = "", onBack = onBack)

        ScreenColumn {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconAvatar(
                    Icons.Outlined.Groups,
                    size = 70.dp
                )
            }

            Text(
                text = stringResource(
                    R.string.account_type_choose_account_type
                ),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(
                    R.string.account_type_choose_experience_that_fits
                ),
                color = BizMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            TypeCard(
                title = stringResource(
                    R.string.account_type_service_provider
                ),
                subtitle = stringResource(
                    R.string.account_type_i_m_looking_projects
                ),
                icon = Icons.Outlined.TrackChanges
            ) {
                onSelect(Role.PROVIDER)
            }

            TypeCard(
                title = stringResource(
                    R.string.account_type_individual_looking_service
                ),
                subtitle = stringResource(
                    R.string.account_type_i_want_find_professional
                ),
                icon = Icons.Outlined.Person
            ) {
                onSelect(Role.SEEKER)
            }

            TypeCard(
                title = stringResource(
                    R.string.account_type_company_or_organization
                ),
                subtitle = stringResource(
                    R.string.account_type_i_post_opportunities_look
                ),
                icon = Icons.Outlined.WorkOutline
            ) {
                onSelect(Role.COMPANY)
            }
        }
    }
}

@Composable
private fun TypeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    BizCard(onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconAvatar(icon, size = 56.dp)

            Spacer(Modifier.width(14.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall
                )

                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = BizMuted
                )
            }
        }
    }
}
