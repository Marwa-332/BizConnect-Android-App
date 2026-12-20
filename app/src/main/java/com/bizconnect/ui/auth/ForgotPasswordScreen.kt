// Screen 05 — Forgot Password · Owner: Marwa Abdulaziz
package com.bizconnect.ui.auth

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.res.stringResource
import com.bizconnect.R
import android.util.Patterns
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Forgot Password: enter email → "Send reset link" → "Check your inbox" with a 10-second countdown
 * → the (simulated) link opens → choose a new password → saved in Room → back to login.
 * The same screen is used for "Change password" in every profile (fromProfile = true, email filled in).
 */
@Composable
fun ForgotPasswordRoute(
    onBack: () -> Unit,
    onBackToLogin: () -> Unit = onBack,
    fromProfile: Boolean = false,
    viewModel: ForgotPasswordViewModel = viewModel(
        key = "forgot_password_$fromProfile",
        factory = ForgotPasswordViewModel.factory(fromProfile),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ForgotPasswordScreen(
        loading = state.loading,
        emailNotFound = state.emailNotFound,
        sent = state.linkSent,
        onBack = onBack,
        onSend = viewModel::sendResetLink,
        onEmailChange = viewModel::clearError,
        onChangeEmail = viewModel::reset,
        onBackToLogin = onBackToLogin,
        prefillEmail = state.prefillEmail,
        secondsLeft = state.secondsLeft,
        linkOpened = state.linkOpened,
        saving = state.saving,
        saveFailed = state.saveFailed,
        passwordChanged = state.passwordChanged,
        onSetPassword = viewModel::setNewPassword,
    )
}

private enum class ForgotStep { FORM, SENT, NEW_PASSWORD, DONE }

@Composable
fun ForgotPasswordScreen(
    loading: Boolean,
    emailNotFound: Boolean,
    sent: Boolean,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    onEmailChange: () -> Unit,
    onChangeEmail: () -> Unit,
    onBackToLogin: () -> Unit = onBack,
    prefillEmail: String = "",
    secondsLeft: Int = 0,
    linkOpened: Boolean = false,
    saving: Boolean = false,
    saveFailed: Boolean = false,
    passwordChanged: Boolean = false,
    onSetPassword: (String) -> Unit = {},
) {
    var email by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    // From a profile the email of the logged-in account is filled in for the user.
    LaunchedEffect(prefillEmail) {
        if (email.isEmpty() && prefillEmail.isNotEmpty()) email = prefillEmail
    }

    val emailOk = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    val step = when {
        passwordChanged -> ForgotStep.DONE
        linkOpened -> ForgotStep.NEW_PASSWORD
        sent -> ForgotStep.SENT
        else -> ForgotStep.FORM
    }

    fun send() {
        submitted = true
        if (emailOk && !loading) onSend(email)
    }

    AuthScaffold {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AuthBackButton(onBack)
                Text(
                    stringResource(R.string.forgot_password_reset_password),
                    color = AuthColors.Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(Modifier.height(48.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn(tween(350)) + slideInVertically(tween(350)) { it / 12 }) togetherWith fadeOut(tween(150))
                },
                label = "forgotContent",
            ) { current ->
                when (current) {
                    ForgotStep.DONE -> DoneContent(onBackToLogin = onBackToLogin)
                    ForgotStep.NEW_PASSWORD -> NewPasswordContent(
                        email = email.trim(),
                        saving = saving,
                        saveFailed = saveFailed,
                        onSave = onSetPassword,
                    )
                    ForgotStep.SENT -> SentContent(
                        email = email.trim(),
                        seconds = secondsLeft,
                        onChangeEmail = onChangeEmail,
                        onBackToLogin = onBackToLogin,
                    )
                    ForgotStep.FORM -> FormContent(
                        email = email,
                        onEmailChange = { email = it; onEmailChange() },
                        error = when {
                            submitted && !emailOk -> stringResource(R.string.forgot_password_enter_valid_email_address)
                            emailNotFound -> stringResource(R.string.forgot_password_email_not_found)
                            else -> null
                        },
                        loading = loading,
                        onSend = { send() },
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FormContent(
    email: String,
    onEmailChange: (String) -> Unit,
    error: String?,
    loading: Boolean,
    onSend: () -> Unit,
) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .appear(0)
                .size(88.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(AuthColors.Mint),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Email, contentDescription = null, tint = AuthColors.Teal, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(28.dp))
        Column(Modifier.appear(1), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                stringResource(R.string.forgot_password_forgot_password),
                color = AuthColors.Ink,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.forgot_password_enter_email_send_secure),
                color = AuthColors.Muted,
                fontSize = 16.sp,
                lineHeight = 26.sp,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(32.dp))
        AuthTextField(
            label = stringResource(R.string.forgot_password_email),
            value = email,
            onValueChange = onEmailChange,
            placeholder = "name@example.com",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done,
            onImeAction = onSend,
            error = error,
            modifier = Modifier.appear(2),
        )
        Spacer(Modifier.height(24.dp))
        AuthPrimaryButton(
            text = stringResource(R.string.forgot_password_send_reset_link),
            onClick = onSend,
            loading = loading,
            modifier = Modifier.appear(3),
        )
    }
}

@Composable
private fun SentContent(
    email: String,
    seconds: Int,
    onChangeEmail: () -> Unit,
    onBackToLogin: () -> Unit,
) {
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 180f)) }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .graphicsLayer {
                    scaleX = pop.value
                    scaleY = pop.value
                }
                .size(104.dp)
                .clip(CircleShape)
                .background(AuthColors.Mint),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(AuthColors.Forest),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = AuthColors.Lime, modifier = Modifier.size(34.dp))
            }
        }
        Spacer(Modifier.height(28.dp))
        Text(
            stringResource(R.string.forgot_password_check_inbox),
            color = AuthColors.Ink,
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(R.string.forgot_password_sent_reset_link),
            color = AuthColors.Muted,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
        )
        Text(
            email,
            color = AuthColors.Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.forgot_password_if_doesn_arrive_check),
            color = AuthColors.Muted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(32.dp))
        AuthPrimaryButton(
            text = stringResource(R.string.forgot_password_back_log),
            onClick = onBackToLogin,
        )
        Spacer(Modifier.height(14.dp))

        // The app has no email server: after 10 seconds the link "opens" by itself.
        Text(
            stringResource(R.string.forgot_password_link_opens_in, seconds.toString()),
            color = AuthColors.Teal,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        Text(
            stringResource(R.string.forgot_password_use_different_email),
            color = AuthColors.Muted,
            fontSize = 14.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onChangeEmail)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun NewPasswordContent(
    email: String,
    saving: Boolean,
    saveFailed: Boolean,
    onSave: (String) -> Unit,
) {
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var tried by rememberSaveable { mutableStateOf(false) }

    val lengthOk = password.length >= 8
    val matches = password == confirm

    fun save() {
        tried = true
        if (lengthOk && matches && !saving) onSave(password)
    }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(AuthColors.Mint),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = AuthColors.Teal, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(28.dp))
        Text(
            stringResource(R.string.forgot_password_new_password_title),
            color = AuthColors.Ink,
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(R.string.forgot_password_new_password_for, email),
            color = AuthColors.Muted,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        AuthTextField(
            label = stringResource(R.string.forgot_password_new_password),
            value = password,
            onValueChange = { password = it },
            placeholder = stringResource(R.string.forgot_password_min_8),
            isPassword = true,
            error = if (tried && !lengthOk) stringResource(R.string.forgot_password_min_8) else null,
        )
        Spacer(Modifier.height(16.dp))
        AuthTextField(
            label = stringResource(R.string.forgot_password_confirm_password),
            value = confirm,
            onValueChange = { confirm = it },
            placeholder = stringResource(R.string.forgot_password_confirm_password),
            isPassword = true,
            imeAction = ImeAction.Done,
            onImeAction = { save() },
            error = when {
                tried && !matches -> stringResource(R.string.forgot_password_mismatch)
                saveFailed -> stringResource(R.string.forgot_password_save_failed)
                else -> null
            },
        )
        Spacer(Modifier.height(24.dp))
        AuthPrimaryButton(
            text = stringResource(R.string.forgot_password_save),
            onClick = { save() },
            loading = saving,
        )
    }
}

@Composable
private fun DoneContent(onBackToLogin: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(104.dp).clip(CircleShape).background(AuthColors.Mint),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(AuthColors.Forest),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = AuthColors.Lime, modifier = Modifier.size(34.dp))
            }
        }
        Spacer(Modifier.height(28.dp))
        Text(
            stringResource(R.string.forgot_password_changed),
            color = AuthColors.Ink,
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(R.string.forgot_password_login_with_new),
            color = AuthColors.Muted,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        AuthPrimaryButton(
            text = stringResource(R.string.forgot_password_back_log),
            onClick = onBackToLogin,
        )
    }
}
