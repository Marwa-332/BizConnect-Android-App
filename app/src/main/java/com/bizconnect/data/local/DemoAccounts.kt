// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.local

/**
 * Ids of the demo accounts created by DatabaseSeeder. The quick-login buttons on the Login screen
 * open these accounts, and SessionManager starts with them until someone logs in.
 * Password for all three: Demo@1234
 */
object DemoAccounts {
    const val PASSWORD = "Demo@1234"

    const val PROVIDER_EMAIL = "provider@bizconnect.sa" // سامي الحربي
    const val PROVIDER_USER_ID = 17L
    const val PROVIDER_ID = 8L

    const val SEEKER_EMAIL = "seeker@bizconnect.sa"     // محمد العتيبي
    const val SEEKER_USER_ID = 30L

    const val COMPANY_EMAIL = "company@bizconnect.sa"   // رِواء للعطور
    const val COMPANY_USER_ID = 1L
    const val COMPANY_ID = 1L
}
