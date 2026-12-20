// Screen 04 — Login · Owner: Marwa Abdulaziz
package com.bizconnect.ui.auth

import androidx.compose.animation.animateContentSize
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.domain.model.AccountType
import androidx.compose.ui.res.stringResource
import com.bizconnect.R
import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bizconnect.ui.theme.Role

/**
 * Login: email + password, forgot-password link, and a quick preview panel that jumps
 * straight into the provider / seeker / company flows (handy for demos and grading).
 */
@Composable
fun LoginRoute(
    onBack: () -> Unit,
    onLoggedIn: (AccountType) -> Unit,
    onForgot: () -> Unit,
    onSignUp: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = LoginViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Navigate once, after the repository says the login succeeded.
    LaunchedEffect(state.loggedInAs) {
        state.loggedInAs?.let { type ->
            viewModel.onNavigated()
            onLoggedIn(type)
        }
    }

    LoginScreen(
        loading = state.loading,
        wrongCredentials = state.wrongCredentials,
        onBack = onBack,
        onLogin = viewModel::login,
        onInputChange = viewModel::clearError,
        onForgot = onForgot,
        onSignUp = onSignUp,
    )
}

@Composable
fun LoginScreen(
    loading: Boolean,
    wrongCredentials: Boolean,
    onBack: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onInputChange: () -> Unit,
    onForgot: () -> Unit,
    onSignUp: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    // Account-type info panel: only explains each type, it never signs anyone in.
    var picked by rememberSaveable { mutableStateOf<AuthRole?>(null) }

    val emailOk = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val passwordOk = password.isNotEmpty()

    fun submit() {
        submitted = true
        if (emailOk && passwordOk && !loading) onLogin(email, password)
    }

    AuthScaffold {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            AuthBackButton(onBack, Modifier.appear(0))
            Spacer(Modifier.height(20.dp))
            AuthLogoLockup(Modifier.appear(1))
            Spacer(Modifier.height(24.dp))

            Column(Modifier.appear(2)) {
                Text(
                    stringResource(R.string.login_welcome_back),
                    color = AuthColors.Ink,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.login_log_follow_opportunities_requests),
                    color = AuthColors.Muted,
                    fontSize = 16.sp,
                )
            }

            Spacer(Modifier.height(24.dp))

            AuthTextField(
                label = stringResource(R.string.login_email),
                value = email,
                onValueChange = { email = it; onInputChange() },
                placeholder = "name@example.com",
                leading = Icons.Default.Email,
                keyboardType = KeyboardType.Email,
                error = if (submitted && !emailOk) stringResource(R.string.login_enter_valid_email_address) else null,
                modifier = Modifier.appear(3),
            )
            Spacer(Modifier.height(16.dp))
            AuthTextField(
                label = stringResource(R.string.login_password),
                value = password,
                onValueChange = { password = it; onInputChange() },
                placeholder = stringResource(R.string.login_enter_password),
                leading = Icons.Default.Lock,
                isPassword = true,
                imeAction = ImeAction.Done,
                onImeAction = { submit() },
                error = when {
                    submitted && !passwordOk -> stringResource(R.string.login_enter_password)
                    wrongCredentials -> stringResource(R.string.login_wrong_credentials)
                    else -> null
                },
                modifier = Modifier.appear(4),
            )

            Text(
                stringResource(R.string.login_forgot_password),
                color = AuthColors.Teal,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .appear(5)
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onForgot)
                    .padding(vertical = 8.dp, horizontal = 4.dp),
            )

            Spacer(Modifier.height(10.dp))
            AuthPrimaryButton(
                text = stringResource(R.string.login_log),
                onClick = { submit() },
                loading = loading,
                modifier = Modifier.appear(6),
            )

            Spacer(Modifier.height(20.dp))
            AccountTypesInfoPanel(
                selected = picked,
                onPick = { role -> picked = if (picked == role) null else role },
                modifier = Modifier.appear(7),
            )

            Spacer(Modifier.height(16.dp))
            AuthBottomLink(
                prefix = stringResource(R.string.login_don_have_account),
                action = stringResource(R.string.login_sign_up),
                onClick = onSignUp,
                modifier = Modifier.appear(8),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AuthRole.info(): String = when (this) {
    AuthRole.Provider -> stringResource(R.string.login_info_provider)
    AuthRole.Seeker -> stringResource(R.string.login_info_seeker)
    AuthRole.Company -> stringResource(R.string.login_info_company)
}

/** Explains what each account type offers. Tapping a type shows its description; nothing is logged in. */
@Composable
private fun AccountTypesInfoPanel(
    selected: AuthRole?,
    onPick: (AuthRole) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AuthColors.Mint.copy(alpha = 0.6f))
            .drawBehind {
                drawRoundRect(
                    color = AuthColors.Teal.copy(alpha = 0.45f),
                    cornerRadius = CornerRadius(24.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx(), pathEffect = dash),
                )
            }
            .animateContentSize()
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.login_account_types_title),
            color = AuthColors.Teal,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(AuthRole.Provider, AuthRole.Seeker, AuthRole.Company).forEach { role ->
                AuthRoleTile(
                    role = role,
                    selected = selected == role,
                    onClick = { onPick(role) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        if (selected != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                selected.info(),
                color = AuthColors.Ink,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}
