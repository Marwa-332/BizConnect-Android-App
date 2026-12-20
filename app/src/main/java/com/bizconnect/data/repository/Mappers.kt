// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.repository

import com.bizconnect.data.local.NotificationEntity
import com.bizconnect.data.local.OpportunityWithCompany
import com.bizconnect.data.local.OrderRow
import com.bizconnect.data.local.PortfolioItemEntity
import com.bizconnect.data.local.ProviderWithUser
import com.bizconnect.data.local.ReviewWithAuthor
import com.bizconnect.data.local.ServicePackageEntity
import com.bizconnect.data.local.SkillEntity
import com.bizconnect.data.local.UserEntity
import com.bizconnect.domain.model.AccountType
import com.bizconnect.domain.model.AppNotification
import com.bizconnect.domain.model.ApplicationStatus
import com.bizconnect.domain.model.NotificationType
import com.bizconnect.domain.model.Opportunity
import com.bizconnect.domain.model.Order
import com.bizconnect.domain.model.PortfolioWork
import com.bizconnect.domain.model.RequestStatus
import com.bizconnect.domain.model.Review
import com.bizconnect.domain.model.ServicePackage
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.domain.model.Skill
import com.bizconnect.domain.model.UserProfile
import com.bizconnect.data.settings.AppLanguage
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

// Entity (database) → domain model (screens). Text formats match what the screens showed from SampleData.
// Dates, "منذ ساعتين", currency and work mode follow the app language (AppLanguage).
// Content typed by users (names, titles, descriptions) is shown as it was written.

private const val MINUTE = 60_000L
private const val HOUR = 60 * MINUTE
private const val DAY = 24 * HOUR

private val arabicMonths = listOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)
private val englishMonths = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

private fun ar(arabic: String, english: String) = if (AppLanguage.isArabic) arabic else english

/** 1734000000000 → "18 ديسمبر" / "18 Dec" */
internal fun Long.toArabicDate(): String {
    val calendar = Calendar.getInstance().apply { timeInMillis = this@toArabicDate }
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    val month = calendar.get(Calendar.MONTH)
    return ar("$day ${arabicMonths[month]}", "$day ${englishMonths[month]}")
}

/** Time since a moment, as in the design: "الآن", "منذ 5 دقائق", "منذ ساعتين", "أمس", "منذ 3 أيام". */
internal fun Long.toTimeAgo(now: Long = System.currentTimeMillis()): String {
    val diff = (now - this).coerceAtLeast(0)
    val minutes = diff / MINUTE
    val hours = diff / HOUR
    val days = diff / DAY
    return when {
        diff < MINUTE -> ar("الآن", "Just now")
        diff < HOUR -> ar("منذ $minutes دقيقة", "$minutes min ago")
        diff < 2 * HOUR -> ar("منذ ساعة", "1 hour ago")
        diff < 3 * HOUR -> ar("منذ ساعتين", "2 hours ago")
        diff < DAY -> ar("منذ $hours ساعات", "$hours hours ago")
        diff < 2 * DAY -> ar("أمس", "Yesterday")
        diff < 3 * DAY -> ar("منذ يومين", "2 days ago")
        diff < 7 * DAY -> ar("منذ $days أيام", "$days days ago")
        diff < 14 * DAY -> ar("منذ أسبوع", "1 week ago")
        diff < 30 * DAY -> ar("منذ ${days / 7} أسابيع", "${days / 7} weeks ago")
        else -> toArabicDate()
    }
}

private fun Double.riyal(): String = NumberFormat.getIntegerInstance(Locale.US).format(roundToInt())

private fun currency() = ar("ر.س", "SAR")

/** "2,500 - 3,500 ر.س" or "1,800 ر.س" (English: "SAR 2,500 - 3,500") */
internal fun budgetText(min: Double, max: Double): String {
    val amount = if (min == max) min.riyal() else "${min.riyal()} - ${max.riyal()}"
    return ar("$amount ${currency()}", "${currency()} $amount")
}

/** REMOTE → "عن بُعد", HYBRID → "هجين", ONSITE → the city. */
internal fun placeText(workMode: String, city: String?): String = when (workMode) {
    "REMOTE" -> ar("عن بُعد", "Remote")
    "HYBRID" -> ar("هجين", "Hybrid")
    else -> city ?: ar("حضوري", "On-site")
}

internal fun OpportunityWithCompany.toDomain(matchPercent: Int): Opportunity = Opportunity(
    id = opportunity.id,
    title = opportunity.title,
    organization = companyName,
    category = opportunity.category,
    matchPercent = matchPercent,
    budget = budgetText(opportunity.budgetMin, opportunity.budgetMax),
    place = placeText(opportunity.workMode, opportunity.city),
    postedAgo = opportunity.createdAt.toTimeAgo(),
    deadline = if (opportunity.deadline == 0L) ar("مفتوح", "Open") else opportunity.deadline.toArabicDate(),
    tags = opportunity.requiredSkills,
    description = opportunity.description,
    requirements = opportunity.requirements?.lines()?.filter { it.isNotBlank() }.orEmpty()
)

internal fun ServicePackageEntity.toDomain(): ServicePackage = ServicePackage(
    title = title,
    price = price.roundToInt(),
    deliveryDays = deliveryDays,
    inclusions = inclusions
)

private val noPackage = ServicePackage(title = "", price = 0, deliveryDays = 0, inclusions = emptyList())

internal fun ProviderWithUser.toDomain(basicPackage: ServicePackageEntity?): ServiceProvider = ServiceProvider(
    id = provider.id,
    name = name,
    specialty = provider.title,
    category = category ?: "",
    rating = provider.rating,
    reviewCount = provider.reviewCount,
    startingPrice = provider.startingPrice.roundToInt(),
    city = provider.city,
    imageKey = provider.coverUrl ?: "design",
    experienceYears = provider.experienceYears,
    completionRate = provider.completionRate,
    about = provider.bio.orEmpty(),
    basicPackage = basicPackage?.toDomain() ?: noPackage
)

internal fun ReviewWithAuthor.toDomain(): Review = Review(
    author = authorName,
    rating = review.rating,
    comment = review.comment.orEmpty(),
    timeAgo = review.createdAt.toTimeAgo(),
    id = review.id
)

internal fun orderCode(id: Long) = "BC-$id"

internal fun parseOrderCode(code: String): Long? = code.removePrefix("BC-").toLongOrNull()

internal fun OrderRow.toDomain(): Order = Order(
    code = orderCode(request.id),
    service = packageTitle,
    providerName = providerName,
    status = runCatching { RequestStatus.valueOf(request.status) }.getOrDefault(RequestStatus.RECEIVED),
    paid = request.paymentStatus == "PAID",
    price = request.totalAmount.roundToInt(),
    deliveryDate = request.preferredDate.toArabicDate(),
    id = request.id,
    providerId = request.providerId,
    details = request.details,
    contactMethod = request.contactMethod,
    reviewed = reviewed
)

internal fun NotificationEntity.toDomain(): AppNotification = AppNotification(
    title = title,
    body = body,
    timeAgo = createdAt.toTimeAgo(),
    type = runCatching { NotificationType.valueOf(type) }.getOrDefault(NotificationType.SYSTEM),
    id = id,
    isRead = isRead
)

internal fun String.toApplicationStatus(): ApplicationStatus =
    runCatching { ApplicationStatus.valueOf(this) }.getOrDefault(ApplicationStatus.UNDER_REVIEW)

internal fun UserEntity.toDomain(): UserProfile = UserProfile(
    id = id,
    fullName = fullName,
    email = email,
    accountType = runCatching { AccountType.valueOf(accountType) }.getOrDefault(AccountType.SEEKER),
    city = city,
    phone = phone
)

internal fun SkillEntity.toDomain(): Skill = Skill(id = id, name = name, category = category)

internal fun PortfolioItemEntity.toDomain(): PortfolioWork = PortfolioWork(id = id, title = title, imageKey = imageUrl)
