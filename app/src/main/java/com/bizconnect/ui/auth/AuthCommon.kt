// Shared auth components for screens 01–05 · Owner: Marwa Abdulaziz
package com.bizconnect.ui.auth
import androidx.compose.ui.res.stringResource
import com.bizconnect.R
import com.bizconnect.data.settings.AppLanguage

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ───────────────────────── Tokens ─────────────────────────

object AuthColors {
    val Forest = Color(0xFF173A38)
    val Lime = Color(0xFFD9F24F)
    val Teal = Color(0xFF2F6F68)
    val Mint = Color(0xFFE6EFEC)
    val Surface = Color(0xFFFAFAFA)
    val Ink = Color(0xFF111C2E)
    val Muted = Color(0xFF6B7A90)
    val Border = Color(0xFFE2E6EA)
    val Error = Color(0xFFC0392B)
    val Warning = Color(0xFFE0A100)
}

// ───────────────────────── Language (AR / EN) ─────────────────────────
// Uses the app-wide language (data/settings/AppLanguage), so the switch on these screens
// and the switch on every other screen are the same setting, and it is saved.

object AuthLang {
    val isArabic: Boolean get() = AppLanguage.isArabic
    fun toggle() = AppLanguage.toggle()
}

enum class AuthRole { Provider, Seeker, Company }

@Composable
fun AuthRole.label(): String = when (this) {
    AuthRole.Provider -> stringResource(R.string.auth_common_provider)
    AuthRole.Seeker -> stringResource(R.string.auth_common_seeker)
    AuthRole.Company -> stringResource(R.string.auth_common_company)
}

// ───────────────────────── Scaffold ─────────────────────────

/**
 * Wraps every auth screen: applies RTL/LTR, system-bar + keyboard insets,
 * and the EN/AR toggle in the top corner. (System-bar padding comes from the NavHost Scaffold.)
 */
@Composable
fun AuthScaffold(
    modifier: Modifier = Modifier,
    background: Color = AuthColors.Surface,
    darkChrome: Boolean = false,
    backdrop: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    val direction = if (AuthLang.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Box(modifier.fillMaxSize().background(background)) {
            backdrop()
            Column(Modifier.fillMaxSize().imePadding()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    AuthLangToggle(dark = darkChrome)
                }
                Box(Modifier.weight(1f).fillMaxWidth(), content = content)
            }
        }
    }
}

@Composable
fun AuthLangToggle(modifier: Modifier = Modifier, dark: Boolean = false) {
    val shape = RoundedCornerShape(12.dp)
    val bg = if (dark) Color.White.copy(alpha = 0.12f) else Color.White
    val fg = if (dark) Color.White else AuthColors.Forest
    val line = if (dark) Color.White.copy(alpha = 0.25f) else AuthColors.Border
    Box(
        modifier
            .height(40.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, line, shape)
            .clickable { AuthLang.toggle() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (AuthLang.isArabic) "EN" else "عربي",
            color = fg,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

// ───────────────────────── Logo ─────────────────────────

@Composable
fun AuthTargetGlyph(diameter: Dp, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(diameter)) {
        val s = this.size.minDimension
        val stroke = s * 0.11f
        drawCircle(color, radius = (s - stroke) / 2f, style = Stroke(stroke))
        drawCircle(color, radius = s * 0.27f, style = Stroke(stroke))
        drawCircle(color, radius = s * 0.08f)
    }
}

@Composable
fun AuthBriefcaseGlyph(glyphSize: Dp, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(glyphSize)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.09f
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.08f, h * 0.30f),
            size = Size(w * 0.84f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.12f),
            style = Stroke(sw),
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.34f, h * 0.12f),
            size = Size(w * 0.32f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.06f),
            style = Stroke(sw),
        )
        drawLine(color, Offset(w * 0.08f, h * 0.55f), Offset(w * 0.92f, h * 0.55f), strokeWidth = sw)
    }
}

@Composable
fun AuthRoleIcon(role: AuthRole, tint: Color, modifier: Modifier = Modifier, iconSize: Dp = 24.dp) {
    when (role) {
        AuthRole.Provider -> AuthTargetGlyph(iconSize, tint, modifier)
        AuthRole.Seeker -> Icon(Icons.Default.Person, contentDescription = null, modifier = modifier.size(iconSize), tint = tint)
        AuthRole.Company -> AuthBriefcaseGlyph(iconSize, tint, modifier)
    }
}

@Composable
fun AuthLogoMark(
    markSize: Dp,
    container: Color,
    ink: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .size(markSize)
            .clip(RoundedCornerShape(markSize * 0.28f))
            .background(container),
        contentAlignment = Alignment.Center,
    ) {
        AuthTargetGlyph(markSize * 0.46f, ink)
    }
}

@Composable
fun AuthLogoLockup(
    modifier: Modifier = Modifier,
    markSize: Dp = 44.dp,
    textSize: TextUnit = 22.sp,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AuthLogoMark(markSize, AuthColors.Forest, AuthColors.Lime)
        Text("BizConnect", color = AuthColors.Forest, fontSize = textSize, fontWeight = FontWeight.Bold)
    }
}

// ───────────────────────── Buttons & links ─────────────────────────

@Composable
fun AuthBackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier
            .size(44.dp)
            .clip(shape)
            .background(Color.White)
            .border(1.dp, AuthColors.Border, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.auth_common_back),
            tint = AuthColors.Ink,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, label = "buttonPress")
    val shape = RoundedCornerShape(20.dp)
    Button(
        onClick = { if (!loading) onClick() },
        enabled = enabled,
        interactionSource = source,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = AuthColors.Forest,
            contentColor = Color.White,
            disabledContainerColor = AuthColors.Forest.copy(alpha = 0.35f),
            disabledContentColor = Color.White.copy(alpha = 0.8f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = AuthColors.Forest.copy(alpha = 0.25f),
                spotColor = AuthColors.Forest.copy(alpha = 0.25f),
            ),
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(22.dp), color = AuthColors.Lime, strokeWidth = 2.5.dp)
        } else {
            Text(text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun AuthBottomLink(prefix: String, action: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(prefix, color = AuthColors.Muted, fontSize = 15.sp)
        Text(
            action,
            color = AuthColors.Teal,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 6.dp, vertical = 8.dp),
        )
    }
}

// ───────────────────────── Text field ─────────────────────────

@Composable
fun AuthTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    error: String? = null,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
) {
    var revealed by remember { mutableStateOf(false) }
    Column(modifier) {
        Text(label, color = AuthColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            textStyle = LocalTextStyle.current.copy(fontSize = 16.sp, color = AuthColors.Ink),
            placeholder = { Text(placeholder, color = AuthColors.Muted.copy(alpha = 0.75f), fontSize = 16.sp) },
            leadingIcon = if (leading != null) {
                { Icon(leading, contentDescription = null, tint = AuthColors.Muted, modifier = Modifier.size(20.dp)) }
            } else null,
            trailingIcon = if (isPassword) {
                {
                    Text(
                        text = if (revealed) stringResource(R.string.auth_common_hide) else stringResource(R.string.auth_common_show),
                        color = AuthColors.Teal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { revealed = !revealed }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                    )
                }
            } else null,
            isError = error != null,
            visualTransformation = if (isPassword && !revealed) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(onDone = { onImeAction() }, onGo = { onImeAction() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AuthColors.Teal,
                unfocusedBorderColor = AuthColors.Border,
                errorBorderColor = AuthColors.Error,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                errorContainerColor = Color.White,
                cursorColor = AuthColors.Teal,
                focusedTextColor = AuthColors.Ink,
                unfocusedTextColor = AuthColors.Ink,
            ),
        )
        if (error != null) {
            Text(
                error,
                color = AuthColors.Error,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp),
            )
        }
    }
}

// ───────────────────────── Role tile (Sign Up + quick login) ─────────────────────────

@Composable
fun AuthRoleTile(
    role: AuthRole,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    val bg by animateColorAsState(if (selected) AuthColors.Forest else Color.White, label = "tileBg")
    val fg by animateColorAsState(if (selected) Color.White else AuthColors.Ink, label = "tileFg")
    val tint by animateColorAsState(if (selected) AuthColors.Lime else AuthColors.Teal, label = "tileTint")
    Column(
        modifier
            .height(78.dp)
            .shadow(if (selected) 6.dp else 1.dp, shape)
            .background(bg)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AuthRoleIcon(role, tint, iconSize = 22.dp)
        Spacer(Modifier.height(6.dp))
        Text(role.label(), color = fg, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

// ───────────────────────── Entrance animation ─────────────────────────

/** Soft fade + rise, staggered by [index]. Use it on the items of a form. */
@Composable
fun Modifier.appear(index: Int): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 70L)
        progress.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
    }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 24.dp.toPx()
    }
}
