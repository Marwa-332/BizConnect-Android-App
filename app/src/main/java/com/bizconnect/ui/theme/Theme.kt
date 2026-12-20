// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.bizconnect.data.settings.AppLanguage

/** The three account types. SHARED is used by auth screens (splash, login …). */
enum class Role { SHARED, PROVIDER, SEEKER, COMPANY }

data class RoleColors(val primary: Color, val accent: Color, val soft: Color)

fun roleColors(role: Role): RoleColors = when (role) {
    Role.SEEKER -> RoleColors(SeekerPrimary, SeekerAccent, SeekerSoft)
    Role.COMPANY -> RoleColors(CompanyPrimary, CompanyAccent, CompanySoft)
    Role.PROVIDER, Role.SHARED -> RoleColors(ProviderPrimary, ProviderAccent, ProviderSoft)
}

/** Current role, so any component can read the theme colours: LocalRole.current */
val LocalRole = staticCompositionLocalOf { Role.SHARED }

/**
 * App theme. Every screen is wrapped in BizConnectTheme(role) by the NavHost,
 * so screens just use MaterialTheme.colorScheme.primary / secondary / primaryContainer.
 * Layout direction follows the app language: RTL for Arabic, LTR for English (see ProvideAppLanguage).
 */
@Composable
fun BizConnectTheme(role: Role = Role.SHARED, content: @Composable () -> Unit) {
    val c = roleColors(role)
    val scheme = lightColorScheme(
        primary = c.primary,
        onPrimary = Color.White,
        secondary = c.accent,
        onSecondary = c.primary,
        primaryContainer = c.soft,
        onPrimaryContainer = c.primary,
        background = BizBackground,
        onBackground = BizInk,
        surface = BizCard,
        onSurface = BizInk,
        surfaceVariant = Color(0xFFF1F5F9),
        onSurfaceVariant = BizMuted,
        outline = BizBorder,
        error = StatusError
    )
    CompositionLocalProvider(
        LocalRole provides role,
        LocalLayoutDirection provides if (AppLanguage.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        MaterialTheme(colorScheme = scheme, typography = BizTypography, content = content)
    }
}
