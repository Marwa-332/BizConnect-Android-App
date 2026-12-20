// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.domain.repository

import com.bizconnect.domain.model.AccountType
import com.bizconnect.domain.model.AppNotification
import com.bizconnect.domain.model.AuthResult
import com.bizconnect.domain.model.Candidate
import com.bizconnect.domain.model.JobApplication
import com.bizconnect.domain.model.Opportunity
import com.bizconnect.domain.model.Order
import com.bizconnect.domain.model.PortfolioWork
import com.bizconnect.domain.model.ProviderFilter
import com.bizconnect.domain.model.Review
import com.bizconnect.domain.model.ServicePackage
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.domain.model.Skill
import com.bizconnect.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

// Repository interfaces live in the Domain layer; the Room implementations live in data/repository.
// Every "observe…" function returns a Flow: collect it in a ViewModel (stateIn) and the screen
// updates by itself after any change in the database.

/** Login, sign up, account type and password (screens 03, 04, 06, 21). */
interface AuthRepository {
    suspend fun login(email: String, password: String): AuthResult
    suspend fun signUp(fullName: String, email: String, password: String): AuthResult
    /** After sign up: creates the provider or company row for the chosen type. */
    suspend fun setAccountType(type: AccountType)
    /** Quick-login buttons on the Login screen. */
    suspend fun useDemoAccount(type: AccountType)
    /** true when an account with this email exists (Forgot Password checks it before sending the link). */
    suspend fun emailExists(email: String): Boolean
    /** false when the current password is wrong. */
    suspend fun changePassword(currentPassword: String, newPassword: String): Boolean
    /** Reset link flow (screen 05): sets a new password for the account with this email. */
    suspend fun resetPassword(email: String, newPassword: String): Boolean
    fun observeCurrentUser(): Flow<UserProfile?>
    suspend fun updateProfile(fullName: String, city: String?, phone: String?)
    fun logout()
}

/** Service Provider side: opportunities, applications, saved, portfolio, skills (screens 07–20). */
interface OpportunityRepository {
    /** Active opportunities, newest first, with the match % for the logged-in provider. category null or "الكل" = all. */
    fun getOpportunities(category: String?): Flow<List<Opportunity>>
    fun observeOpportunity(id: Long): Flow<Opportunity?>
    fun observeSavedIds(): Flow<Set<Long>>
    fun observeSaved(): Flow<List<Opportunity>>
    suspend fun toggleSaved(opportunityId: Long)
}

interface ApplicationRepository {
    fun observeMyApplications(): Flow<List<JobApplication>>
    fun observeApplicationFor(opportunityId: Long): Flow<JobApplication?>
    /** Saves the application (replaces an older one for the same opportunity) and sends notifications. Returns its id. */
    suspend fun submit(opportunityId: Long, coverLetter: String, priceOffer: Int, durationDays: Int): Long
}

interface ProviderProfileRepository {
    /** The logged-in provider, shown as a ServiceProvider (name, title, city, bio, rating …). */
    fun observeMyProfile(): Flow<ServiceProvider?>
    fun observeMySkills(): Flow<List<Skill>>
    fun observeAllSkills(): Flow<List<Skill>>
    suspend fun setMySkills(skillNames: List<String>)
    suspend fun updateMyProfile(title: String, city: String, bio: String)
    fun observeMyPortfolio(): Flow<List<PortfolioWork>>
    suspend fun addPortfolioWork(title: String, imageKey: String)
    suspend fun deletePortfolioWork(id: Long)
}

/** Service Seeker side: providers, saved providers, reviews (screens 22–24, 30, 32). */
interface ServiceProviderRepository {
    fun searchProviders(query: String, filter: ProviderFilter): Flow<List<ServiceProvider>>
    fun observeProvider(id: Long): Flow<ServiceProvider?>
    fun observePackages(providerId: Long): Flow<List<ServicePackage>>
    fun observeReviews(providerId: Long): Flow<List<Review>>
    fun observeSavedIds(): Flow<Set<Long>>
    fun observeSaved(): Flow<List<ServiceProvider>>
    suspend fun toggleSaved(providerId: Long)
    /** Needs a completed order with this provider that has no review yet; returns false otherwise. */
    suspend fun addReview(providerId: Long, rating: Int, comment: String): Boolean
    /** Company screens: a provider shown as a candidate. */
    fun observeCandidate(providerId: Long): Flow<Candidate?>
}

/** Orders = project_request (screens 25–29). */
interface OrderRepository {
    fun observeMyOrders(): Flow<List<Order>>
    /** code is "BC-<id>", e.g. "BC-2048". */
    fun observeOrder(code: String): Flow<Order?>
    /** Places and pays an order for the provider's basic package. Returns the new order code. */
    suspend fun placeOrder(providerId: Long, details: String, preferredDate: Long, contactMethod: String, paymentMethod: String): String
}

/** Notifications of the logged-in user (screen 18). */
interface NotificationRepository {
    fun observeNotifications(): Flow<List<AppNotification>>
    fun observeUnreadCount(): Flow<Int>
    suspend fun markRead(id: Long)
    suspend fun markAllRead()
}
