// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The app language (Arabic or English), one setting for every screen. Saved in SharedPreferences,
 * so the choice is kept after the app is closed. Arabic is the default.
 *
 * - Composables read [isArabic] (Compose state, so the UI updates at once).
 * - Repositories use [isArabicFlow] to re-format dates and "منذ ساعتين" texts after a switch.
 */
object AppLanguage {
    private const val PREFS = "settings"
    private const val KEY = "language"

    private var prefs: SharedPreferences? = null
    private val _isArabicFlow = MutableStateFlow(true)
    val isArabicFlow: StateFlow<Boolean> = _isArabicFlow.asStateFlow()

    var isArabic by mutableStateOf(true)
        private set

    /** "ar" or "en" */
    val languageTag: String get() = if (isArabic) "ar" else "en"

    /** Called once in BizConnectApp.onCreate. */
    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        apply(prefs?.getString(KEY, "ar") != "en")
    }

    fun setLanguage(arabic: Boolean) {
        apply(arabic)
        prefs?.edit()?.putString(KEY, if (arabic) "ar" else "en")?.apply()
    }

    fun toggle() = setLanguage(!isArabic)

    private fun apply(arabic: Boolean) {
        isArabic = arabic
        _isArabicFlow.value = arabic
    }
}
