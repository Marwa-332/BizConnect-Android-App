// Screen 20 — Portfolio · Owner: Lena Aldossary
package com.bizconnect.ui.provider

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.domain.model.PortfolioWork
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.providerImage
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role

@Composable
fun PortfolioRoute(
    onBack: () -> Unit,
    viewModel: PortfolioViewModel = viewModel(
        factory = PortfolioViewModel.Factory
    )
) {
    val works by viewModel.uiState.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()

    PortfolioScreen(
        works = works,
        editorState = editorState,
        onBack = onBack,
        onAddClick = viewModel::openAddDialog,
        onTitleChange = viewModel::updateWorkTitle,
        onDismiss = viewModel::dismissAddDialog,
        onConfirm = viewModel::addWork
    )
}

// Compatibility with the existing NavHost.
@Composable
fun PortfolioScreen(onBack: () -> Unit) {
    PortfolioRoute(onBack = onBack)
}

@Composable
fun PortfolioScreen(
    works: List<PortfolioWork>,
    editorState: PortfolioEditorState,
    onBack: () -> Unit,
    onAddClick: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {

        Box(Modifier.fillMaxWidth()) {

            BizTopBar(
                title = stringResource(
                    R.string.portfolio_portfolio
                ),
                onBack = onBack
            )

            TextButton(
                onClick = onAddClick,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.portfolio_add
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        ScreenColumn(
            modifier = Modifier.weight(1f),
            spacing = 16.dp
        ) {
            Text(
                text = stringResource(
                    R.string.portfolio_show_best_projects_so
                ),
                color = BizMuted,
                fontSize = 15.sp,
                lineHeight = 24.sp
            )

            works.chunked(2).forEach { pair ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { work ->
                        WorkTile(
                            work = work,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }

    if (editorState.showDialog) {

        AlertDialog(
            onDismissRequest = onDismiss,

            title = {
                Text(
                    stringResource(
                        R.string.portfolio_add_new_work
                    )
                )
            },

            text = {
                Column {
                    OutlinedTextField(
                        value = editorState.workTitle,
                        onValueChange = onTitleChange,
                        enabled = !editorState.isSaving,
                        label = {
                            Text(
                                stringResource(
                                    R.string.portfolio_project_name
                                )
                            )
                        },
                        placeholder = {
                            Text(
                                stringResource(
                                    R.string.portfolio_enter_project_name
                                )
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (editorState.saveFailed) {
                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = stringResource(
                                R.string.service_providers_something_went_wrong
                            ),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },

            confirmButton = {
                TextButton(
                    enabled = editorState.workTitle.isNotBlank()
                        && !editorState.isSaving,
                    onClick = onConfirm
                ) {
                    Text(
                        stringResource(
                            R.string.portfolio_add_2
                        )
                    )
                }
            },

            dismissButton = {
                TextButton(
                    enabled = !editorState.isSaving,
                    onClick = onDismiss
                ) {
                    Text(
                        stringResource(
                            R.string.portfolio_cancel
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun WorkTile(
    work: PortfolioWork,
    modifier: Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Image(
            painter = painterResource(
                providerImage(work.imageKey)
            ),
            contentDescription = work.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.17f)
        )

        Text(
            text = work.title,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    locale = "ar"
)
@Composable
private fun PortfolioPreview() {
    BizConnectTheme(role = Role.PROVIDER) {
        PortfolioScreen(
            works = listOf(
                PortfolioWork(
                    1L,
                    stringResource(
                        R.string.portfolio_brand_identity_project_1
                    ),
                    "desk"
                ),
                PortfolioWork(
                    2L,
                    stringResource(
                        R.string.portfolio_brand_identity_project_2
                    ),
                    "design"
                ),
                PortfolioWork(
                    3L,
                    stringResource(
                        R.string.portfolio_brand_identity_project_3
                    ),
                    "brand"
                )
            ),
            editorState = PortfolioEditorState(),
            onBack = {},
            onAddClick = {},
            onTitleChange = {},
            onDismiss = {},
            onConfirm = {}
        )
    }
}