// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.domain.model

// Domain models — pure Kotlin (no Android imports), shared by all screens.

enum class AccountType { PROVIDER, SEEKER, COMPANY }
enum class WorkMode(val label: String) { REMOTE("عن بُعد"), ONSITE("حضوري"), HYBRID("هجين") }
enum class ApplicationStatus(val label: String) {
    UNDER_REVIEW("قيد المراجعة"), INTERVIEW("مقابلة"), ACCEPTED("مقبول"), REJECTED("مرفوض")
}
enum class RequestStatus(val label: String) {
    RECEIVED("تم الاستلام"), IN_PROGRESS("قيد التنفيذ"), DELIVERED("تم التسليم"), COMPLETED("مكتمل"), CANCELLED("ملغي")
}
enum class NotificationType { APPLICATION, MATCH, INTERVIEW, ORDER, SYSTEM }

data class Opportunity(
    val id: Long,
    val title: String,
    val organization: String,
    val category: String,
    val matchPercent: Int,
    val budget: String,
    val place: String,
    val postedAgo: String,
    val deadline: String,
    val tags: List<String>,
    val description: String,
    val requirements: List<String>
)

data class ServicePackage(
    val title: String,
    val price: Int,
    val deliveryDays: Int,
    val inclusions: List<String>
)

data class ServiceProvider(
    val id: Long,
    val name: String,
    val specialty: String,
    val category: String,
    val rating: Double,
    val reviewCount: Int,
    val startingPrice: Int,
    val city: String,
    val imageKey: String,          // mapped to a drawable in the UI layer
    val experienceYears: Int,
    val completionRate: Int,
    val about: String,
    val basicPackage: ServicePackage
)

data class Review(val author: String, val rating: Int, val comment: String, val timeAgo: String, val id: Long = 0)

data class JobApplication(
    val opportunity: Opportunity,
    val status: ApplicationStatus,
    val updated: String,
    val id: Long = 0,
    val coverLetter: String = "",
    val priceOffer: Int = 0,
    val durationDays: Int = 0
)

data class Order(
    val code: String,
    val service: String,
    val providerName: String,
    val status: RequestStatus,
    val paid: Boolean,
    val price: Int,
    val deliveryDate: String,
    val id: Long = 0,
    val providerId: Long = 0,
    val details: String = "",
    val contactMethod: String = "",
    val reviewed: Boolean = false
)

data class Candidate(
    val id: Long,
    val name: String,
    val title: String,
    val experienceYears: Int,
    val matchPercent: Int,
    val bio: String,
    val skills: List<String> = emptyList()
)

data class AppNotification(
    val title: String,
    val body: String,
    val timeAgo: String,
    val type: NotificationType,
    val id: Long = 0,
    val isRead: Boolean = false
)

/** Filter used by the Service Providers search (M2 walk-through example). */
data class ProviderFilter(
    val category: String? = null,
    val minPrice: Int = 0,
    val maxPrice: Int = Int.MAX_VALUE,
    val minRating: Double = 0.0,
    val city: String? = null
)

/** Logged-in user (any account type). */
data class UserProfile(
    val id: Long,
    val fullName: String,
    val email: String,
    val accountType: AccountType,
    val city: String?,
    val phone: String?
)

/** One item in a provider's portfolio. imageKey is mapped to a drawable in the UI layer. */
data class PortfolioWork(val id: Long, val title: String, val imageKey: String)

/** A skill from the catalogue, with its category (التصميم، التقنية، ...). */
data class Skill(val id: Long, val name: String, val category: String)

/** Price breakdown used by Checkout and Request Confirmed (one formula for both screens). */
data class PriceQuote(val price: Int, val fee: Int, val vat: Int, val total: Int)

/** Result of login / sign up. */
sealed interface AuthResult {
    data class Success(val user: UserProfile) : AuthResult
    data object InvalidCredentials : AuthResult
    data object EmailAlreadyUsed : AuthResult
}
