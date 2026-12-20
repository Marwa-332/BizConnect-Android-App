// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.repository

import android.content.Context
import com.bizconnect.data.local.DemoAccounts
import com.bizconnect.domain.model.AccountType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Who is using the app right now. Saved in SharedPreferences, so it survives closing the app.
 * Each account type keeps its own current account, so the demo buttons can switch between the
 * three parts of the app. Until someone logs in, the demo accounts are used.
 */
class SessionManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("session", Context.MODE_PRIVATE)

    private val _activeUserId = MutableStateFlow(prefs.getLong(KEY_ACTIVE_USER, DemoAccounts.PROVIDER_USER_ID))
    /** The user of the part of the app that was opened last (used by shared screens: notifications, password). */
    val activeUserId: StateFlow<Long> = _activeUserId.asStateFlow()

    val providerUserId: Long get() = prefs.getLong(KEY_PROVIDER_USER, DemoAccounts.PROVIDER_USER_ID)
    val providerId: Long get() = prefs.getLong(KEY_PROVIDER, DemoAccounts.PROVIDER_ID)
    val seekerUserId: Long get() = prefs.getLong(KEY_SEEKER_USER, DemoAccounts.SEEKER_USER_ID)
    val companyUserId: Long get() = prefs.getLong(KEY_COMPANY_USER, DemoAccounts.COMPANY_USER_ID)
    val companyId: Long get() = prefs.getLong(KEY_COMPANY, DemoAccounts.COMPANY_ID)

    /** Called after login / sign up / demo button. roleId = providerId or companyId (not used for seekers). */
    fun signIn(type: AccountType, userId: Long, roleId: Long? = null) {
        prefs.edit().apply {
            when (type) {
                AccountType.PROVIDER -> {
                    putLong(KEY_PROVIDER_USER, userId)
                    roleId?.let { putLong(KEY_PROVIDER, it) }
                }
                AccountType.SEEKER -> putLong(KEY_SEEKER_USER, userId)
                AccountType.COMPANY -> {
                    putLong(KEY_COMPANY_USER, userId)
                    roleId?.let { putLong(KEY_COMPANY, it) }
                }
            }
            putLong(KEY_ACTIVE_USER, userId)
        }.apply()
        _activeUserId.value = userId
    }

    /** Back to the demo accounts. */
    fun signOut() {
        prefs.edit().clear().apply()
        _activeUserId.value = DemoAccounts.PROVIDER_USER_ID
    }

    private companion object {
        const val KEY_ACTIVE_USER = "active_user"
        const val KEY_PROVIDER_USER = "provider_user"
        const val KEY_PROVIDER = "provider"
        const val KEY_SEEKER_USER = "seeker_user"
        const val KEY_COMPANY_USER = "company_user"
        const val KEY_COMPANY = "company"
    }
}
