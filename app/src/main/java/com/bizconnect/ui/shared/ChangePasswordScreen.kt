// Screen 21 — Change Password · Owner: Lena Aldossary
package com.bizconnect.ui.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role

@Composable
fun ChangePasswordRoute(
    onBack: () -> Unit,
    viewModel: ChangePasswordViewModel = viewModel(
        factory = ChangePasswordViewModel.Factory
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ChangePasswordScreen(
        state = state,
        onBack = onBack,
        onCurrentChange = viewModel::updateCurrent,
        onNewPasswordChange = viewModel::updateNewPassword,
        onConfirmChange = viewModel::updateConfirm,
        onSave = viewModel::savePassword
    )
}

// Compatibility with the existing NavHost.
@Composable
fun ChangePasswordScreen(onBack: () -> Unit) {
    ChangePasswordRoute(onBack = onBack)
}

@Composable
fun ChangePasswordScreen(
    state: ChangePasswordUiState,
    onBack: () -> Unit,
    onCurrentChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {

        BizTopBar(
            title = stringResource(
                R.string.change_password_change_password
            ),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        colors.surface,
                        RoundedCornerShape(26.dp)
                    )
                    .padding(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            colors.primaryContainer,
                            RoundedCornerShape(17.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "✓",
                        fontSize = 25.sp,
                        color = colors.onPrimaryContainer
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    stringResource(
                        R.string.change_password_protect_account
                    ),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    stringResource(
                        R.string.change_password_use_strong_password_at
                    ),
                    fontSize = 13.sp,
                    color = colors.onSurfaceVariant,
                    lineHeight = 24.sp
                )
            }

            Spacer(Modifier.height(26.dp))

            ChangePasswordField(
                label = stringResource(
                    R.string.change_password_current_password
                ),
                placeholder = stringResource(
                    R.string.change_password_enter_current_password
                ),
                value = state.current,
                onValueChange = onCurrentChange,
                enabled = !state.isSaving,
                isError = state.result ==
                    PasswordResult.INVALID_CURRENT
            )

            Spacer(Modifier.height(18.dp))

            ChangePasswordField(
                label = stringResource(
                    R.string.change_password_new_password
                ),
                placeholder = stringResource(
                    R.string.change_password_at_least_8_characters
                ),
                value = state.newPassword,
                onValueChange = onNewPasswordChange,
                enabled = !state.isSaving
            )

            Spacer(Modifier.height(18.dp))

            ChangePasswordField(
                label = stringResource(
                    R.string.change_password_confirm_new_password
                ),
                placeholder = stringResource(
                    R.string.change_password_enter_password
                ),
                value = state.confirm,
                onValueChange = onConfirmChange,
                enabled = !state.isSaving,
                isError = state.mismatch
            )

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    stringResource(
                        R.string.change_password_8_characters_or_more
                    ),
                    modifier = Modifier.weight(1f),
                    fontSize = 11.sp,
                    color = if (state.hasLength)
                        colors.primary
                    else
                        colors.onSurfaceVariant
                )

                Text(
                    stringResource(
                        R.string.change_password_number_symbol
                    ),
                    modifier = Modifier.weight(1f),
                    fontSize = 11.sp,
                    color = if (
                        state.hasNumber && state.hasSymbol
                    )
                        colors.primary
                    else
                        colors.onSurfaceVariant
                )
            }

            if (state.mismatch) {
                Spacer(Modifier.height(8.dp))

                Text(
                    stringResource(
                        R.string.change_password_passwords_don_match
                    ),
                    color = colors.error,
                    fontSize = 12.sp
                )
            }

            when (state.result) {
                PasswordResult.SUCCESS -> {
                    Spacer(Modifier.height(8.dp))

                    Text(
                        stringResource(
                            R.string.change_password_saved_successfully
                        ),
                        color = colors.primary,
                        fontSize = 13.sp
                    )
                }

                PasswordResult.INVALID_CURRENT -> {
                    Spacer(Modifier.height(8.dp))

                    Text(
                        stringResource(
                            R.string.change_password_invalid_current
                        ),
                        color = colors.error,
                        fontSize = 13.sp
                    )
                }

                PasswordResult.ERROR -> {
                    Spacer(Modifier.height(8.dp))

                    Text(
                        stringResource(
                            R.string.service_providers_something_went_wrong
                        ),
                        color = colors.error,
                        fontSize = 13.sp
                    )
                }

                PasswordResult.NONE -> Unit
            }

            Spacer(Modifier.height(22.dp))

            Button(
                onClick = onSave,
                enabled = state.valid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(17.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    disabledContainerColor =
                        colors.primary.copy(alpha = 0.4f),
                    disabledContentColor =
                        colors.onPrimary.copy(alpha = 0.7f)
                )
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = colors.primary
                    )
                } else {
                    Text(
                        stringResource(
                            R.string.change_password_save_new_password
                        ),
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun ChangePasswordField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean = true,
    isError: Boolean = false
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            isError = isError,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    placeholder,
                    fontSize = 14.sp,
                    color = colors.onSurfaceVariant
                )
            },
            textStyle = LocalTextStyle.current.copy(
                textAlign = TextAlign.Start,
                fontSize = 14.sp
            ),
            singleLine = true,
            visualTransformation =
                PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outline,
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                cursorColor = colors.primary
            )
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun ChangePasswordPreview() {
    BizConnectTheme(role = Role.SEEKER) {
        ChangePasswordScreen(
            state = ChangePasswordUiState(),
            onBack = {},
            onCurrentChange = {},
            onNewPasswordChange = {},
            onConfirmChange = {},
            onSave = {}
        )
    }
}