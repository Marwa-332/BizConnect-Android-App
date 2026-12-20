// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.ui.theme

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.bizconnect.data.settings.AppLanguage
import java.util.Locale

/**
 * Wraps the whole app (MainActivity). When AppLanguage changes, every stringResource(...) below
 * reads res/values (Arabic) or res/values-en (English), and the layout flips RTL ↔ LTR,
 * without restarting the Activity.
 */
@Composable
fun ProvideAppLanguage(content: @Composable () -> Unit) {
    val isArabic = AppLanguage.isArabic
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current

    val configuration = remember(isArabic, baseConfiguration) {
        val locale = Locale.forLanguageTag(if (isArabic) "ar" else "en")
        Configuration(baseConfiguration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }
    val localizedContext = remember(configuration, baseContext) {
        LocalizedContext(baseContext, baseContext.createConfigurationContext(configuration).resources)
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides configuration,
        LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr,
        content = content
    )
}

/** Same Activity context (dialogs, date pickers and ViewModels keep working), with translated resources. */
private class LocalizedContext(base: Context, private val localizedResources: Resources) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResources
}
