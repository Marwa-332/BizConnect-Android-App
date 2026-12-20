// Screen 32 — Saved Providers · Owner: Maha Alharbi
package com.bizconnect.ui.seeker

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.data.repository.SampleData
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.ProviderCard
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role
import com.bizconnect.ui.theme.BizMuted

@Composable
fun SavedProvidersRoute(
    onBack: () -> Unit,
    onProvider: (Long) -> Unit,
    viewModel: SavedProvidersViewModel = viewModel(
        factory = SavedProvidersViewModel.Factory
    )
) {
    val saved by viewModel.uiState.collectAsStateWithLifecycle()

    SavedProvidersScreen(
        saved = saved,
        onBack = onBack,
        onProvider = onProvider
    )
}

// Keeps the existing navigation compatible.
@Composable
fun SavedProvidersScreen(
    onBack: () -> Unit,
    onProvider: (Long) -> Unit
) {
    SavedProvidersRoute(
        onBack = onBack,
        onProvider = onProvider
    )
}

@Composable
fun SavedProvidersScreen(
    saved: List<ServiceProvider>,
    onBack: () -> Unit,
    onProvider: (Long) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        BizTopBar(
            title = stringResource(
                R.string.saved_providers_saved_service_providers
            ),
            onBack = onBack
        )

        ScreenColumn {
            if (saved.isEmpty()) {
                Text(
                    text = stringResource(
                        R.string.saved_providers_no_saved_service_providers
                    ),
                    color = BizMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                saved.forEach { p ->
                    ProviderCard(
                        p,
                        onClick = { onProvider(p.id) }
                    )

                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun SavedProvidersPreview() {
    BizConnectTheme(role = Role.SEEKER) {
        SavedProvidersScreen(
            saved = SampleData.providers.take(2),
            onBack = {},
            onProvider = {}
        )
    }
}