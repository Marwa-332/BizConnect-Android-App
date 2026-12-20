// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.ui.navigation

import android.net.Uri

/** All routes used by the navigation system. */
object Routes {
    // Auth (shared)
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val SIGN_UP = "signup"
    const val LOGIN = "login"
    const val FORGOT_PASSWORD = "forgot_password"
    /** Registered pattern: the same screen 05 opened from a profile has the email filled in. */
    const val FORGOT_PASSWORD_PATTERN = "forgot_password?fromProfile={fromProfile}"
    const val ACCOUNT_TYPE = "account_type"
    const val CHANGE_PASSWORD = "change_password"
    const val NOTIFICATIONS = "notifications"

    // Service provider
    const val PROVIDER_SETUP = "provider_setup"
    const val SKILLS = "skills"
    const val PROVIDER_HOME = "provider_home"
    const val EXPLORE = "explore"
    const val FILTERS = "filters"
    const val OPPORTUNITY = "opportunity/{opportunityId}"
    const val MATCH = "match/{opportunityId}"
    const val APPLY = "apply/{opportunityId}"
    const val APPLICATION_SUBMITTED = "application_submitted/{opportunityId}"
    const val APPLICATIONS = "applications"
    const val SAVED = "saved"
    const val PROVIDER_PROFILE = "provider_profile"
    const val PORTFOLIO = "portfolio"

    // Service seeker
    const val SEEKER_HOME = "seeker_home"
    const val PROVIDERS = "providers"
    const val PROVIDER_DETAILS = "provider_details/{providerId}"
    const val BOOKING = "booking/{providerId}"
    const val CHECKOUT = "checkout/{providerId}"
    const val REQUEST_CONFIRMED = "request_confirmed/{providerId}?orderCode={orderCode}"
    const val SEEKER_ORDERS = "seeker_orders"
    const val ORDER_DETAILS = "order_details/{orderId}"
    const val REVIEWS = "reviews/{providerId}"
    const val MY_REVIEWS = "my_reviews/{providerId}"
    const val SEEKER_PROFILE = "seeker_profile"
    const val SAVED_PROVIDERS = "saved_providers"

    // Company
    const val COMPANY_HOME = "company_home"
    const val COMPANY_OPPORTUNITIES = "company_opportunities"
    const val POST_OPPORTUNITY = "post_opportunity"
    const val CANDIDATES = "candidates"
    const val OPPORTUNITY_CANDIDATES = "opportunity_candidates/{opportunityId}"
    const val CANDIDATE_PROFILE = "candidate_profile/{candidateId}?applicationId={applicationId}"
    const val COMPANY_PROFILE = "company_profile"

    // Helpers that fill in the arguments
    fun opportunity(id: Long) = "opportunity/$id"
    fun match(id: Long) = "match/$id"
    fun apply(id: Long) = "apply/$id"
    fun applicationSubmitted(id: Long) = "application_submitted/$id"
    fun providerDetails(id: Long) = "provider_details/$id"
    fun booking(id: Long) = "booking/$id"
    fun checkout(id: Long) = "checkout/$id"
    fun requestConfirmed(id: Long, orderCode: String? = null): String =
        if (orderCode == null) "request_confirmed/$id"
        else "request_confirmed/$id?orderCode=${Uri.encode(orderCode)}"
    fun orderDetails(code: String) = "order_details/$code"
    fun reviews(providerId: Long) = "reviews/$providerId"
    fun myReviews(providerId: Long) = "my_reviews/$providerId"
    fun changePassword() = "forgot_password?fromProfile=true"
    fun opportunityCandidates(opportunityId: Long) = "opportunity_candidates/$opportunityId"
    fun candidateProfile(id: Long, applicationId: Long? = null) =
        if (applicationId != null && applicationId > 0) "candidate_profile/$id?applicationId=$applicationId" else "candidate_profile/$id"
}
