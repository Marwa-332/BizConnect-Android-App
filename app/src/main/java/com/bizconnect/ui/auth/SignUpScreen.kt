// Screen 03 — Sign Up · Owner: Marwa Abdulaziz
package com.bizconnect.ui.auth

import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.res.stringResource
import com.bizconnect.R
import android.util.Patterns
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Sign Up: name / email / password with live strength meter and terms checkbox.
 * [onCreateAccount] goes to AccountTypeScreen, where the user picks the role.
 */
@Composable
fun SignUpRoute(
    onBack: () -> Unit,
    onAccountCreated: () -> Unit,
    onLogin: () -> Unit,
    viewModel: SignUpViewModel = viewModel(factory = SignUpViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.accountCreated) {
        if (state.accountCreated) {
            viewModel.onNavigated()
            onAccountCreated()
        }
    }

    SignUpScreen(
        loading = state.loading,
        emailAlreadyUsed = state.emailAlreadyUsed,
        onBack = onBack,
        onCreateAccount = viewModel::signUp,
        onEmailChange = viewModel::clearError,
        onLogin = onLogin,
    )
}

@Composable
fun SignUpScreen(
    loading: Boolean,
    emailAlreadyUsed: Boolean,
    onBack: () -> Unit,
    onCreateAccount: (name: String, email: String, password: String) -> Unit,
    onEmailChange: () -> Unit,
    onLogin: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var agreed by rememberSaveable { mutableStateOf(false) }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val nameOk = name.trim().length >= 2
    val emailOk = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val passwordOk = password.length >= 8
    val formValid = nameOk && emailOk && passwordOk && agreed

    fun submit() {
        submitted = true
        if (formValid && !loading) onCreateAccount(name, email, password)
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
                    stringResource(R.string.sign_up_create_account),
                    color = AuthColors.Ink,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.sign_up_few_simple_steps_opportunities),
                    color = AuthColors.Muted,
                    fontSize = 16.sp,
                )
            }

            Spacer(Modifier.height(24.dp))

            AuthTextField(
                label = stringResource(R.string.sign_up_full_name),
                value = name,
                onValueChange = { name = it },
                placeholder = stringResource(R.string.sign_up_enter_full_name),
                leading = Icons.Default.Person,
                error = if (submitted && !nameOk) stringResource(R.string.sign_up_enter_full_name_2) else null,
                modifier = Modifier.appear(4),
            )
            Spacer(Modifier.height(16.dp))
            AuthTextField(
                label = stringResource(R.string.sign_up_email),
                value = email,
                onValueChange = { email = it; onEmailChange() },
                placeholder = "name@example.com",
                leading = Icons.Default.Email,
                keyboardType = KeyboardType.Email,
                error = when {
                    submitted && !emailOk -> stringResource(R.string.sign_up_enter_valid_email_address)
                    emailAlreadyUsed -> stringResource(R.string.sign_up_email_already_used)
                    else -> null
                },
                modifier = Modifier.appear(5),
            )
            Spacer(Modifier.height(16.dp))
            Column(Modifier.appear(6)) {
                AuthTextField(
                    label = stringResource(R.string.sign_up_password),
                    value = password,
                    onValueChange = { password = it },
                    placeholder = stringResource(R.string.sign_up_at_least_8_characters),
                    leading = Icons.Default.Lock,
                    isPassword = true,
                    imeAction = ImeAction.Done,
                    onImeAction = { submit() },
                    error = if (submitted && !passwordOk) stringResource(R.string.sign_up_password_must_at_least) else null,
                )
                if (password.isNotEmpty()) PasswordStrength(password)
            }

            Spacer(Modifier.height(10.dp))

            Column(Modifier.appear(7)) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(
                        checked = agreed,
                        onCheckedChange = { agreed = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = AuthColors.Forest,
                            checkmarkColor = AuthColors.Lime,
                            uncheckedColor = if (submitted && !agreed) AuthColors.Error else AuthColors.Muted,
                        ),
                    )
                    Text(
                        stringResource(R.string.sign_up_i_agree_terms_use),
                        color = AuthColors.Muted,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { agreed = !agreed },
                    )
                }
                if (submitted && !agreed) {
                    Text(
                        stringResource(R.string.sign_up_accept_terms_continue),
                        color = AuthColors.Error,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            AuthPrimaryButton(
                text = stringResource(R.string.sign_up_create_account_2),
                onClick = { submit() },
                loading = loading,
                modifier = Modifier.appear(8),
            )
            Spacer(Modifier.height(12.dp))
            AuthBottomLink(
                prefix = stringResource(R.string.sign_up_already_have_account),
                action = stringResource(R.string.sign_up_log),
                onClick = onLogin,
                modifier = Modifier.appear(9),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ───────────────────────── Password strength ─────────────────────────

private fun passwordScore(p: String): Int {
    var score = 0
    if (p.length >= 8) score++
    if (p.any { it.isDigit() } && p.any { it.isLetter() }) score++
    if (p.any { it.isUpperCase() } && p.any { it.isLowerCase() }) score++
    if (p.any { !it.isLetterOrDigit() }) score++
    return score
}

@Composable
private fun PasswordStrength(password: String) {
    val score = passwordScore(password)
    val (color, label) = when {
        score <= 1 -> AuthColors.Error to stringResource(R.string.sign_up_weak)
        score == 2 -> AuthColors.Warning to stringResource(R.string.sign_up_fair)
        else -> AuthColors.Teal to stringResource(R.string.sign_up_strong)
    }
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(4) { index ->
            val barColor by animateColorAsState(
                if (index < score) color else AuthColors.Border,
                label = "strengthBar",
            )
            Box(
                Modifier
                    .weight(1f)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(barColor),
            )
        }
        Text(label, color = color, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 6.dp))
    }
}
