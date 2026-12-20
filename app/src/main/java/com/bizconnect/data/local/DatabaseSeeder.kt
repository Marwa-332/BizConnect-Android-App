// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Writes SeedData into an empty database. It runs inside Room's open step (see BizConnectDatabase),
 * where DAOs cannot be used yet, so each row is written as ContentValues.
 * Column names are the entity property names, because the entities have no @ColumnInfo.
 */
internal object DatabaseSeeder {

    fun seed(db: SupportSQLiteDatabase, now: Long) {
        val data = SeedData(now)
        db.beginTransaction()
        try {
            // Parents before children, so every foreign key already exists.
            data.users.forEach { db.put("user", it.values()) }
            data.companies.forEach { db.put("company", it.values()) }
            data.skills.forEach { db.put("skill", it.values()) }
            data.providers.forEach { db.put("service_provider", it.values()) }
            data.providerSkills.forEach { db.put("provider_skill", it.values()) }
            data.portfolio.forEach { db.put("portfolio_item", it.values()) }
            data.packages.forEach { db.put("service_package", it.values()) }
            data.opportunities.forEach { db.put("opportunity", it.values()) }
            data.applications.forEach { db.put("application", it.values()) }
            data.savedOpportunities.forEach { db.put("saved_opportunity", it.values()) }
            data.savedProviders.forEach { db.put("saved_provider", it.values()) }
            data.requests.forEach { db.put("project_request", it.values()) }
            data.reviews.forEach { db.put("review", it.values()) }
            data.notifications.forEach { db.put("notification", it.values()) }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun SupportSQLiteDatabase.put(table: String, values: ContentValues) {
        insert(table, SQLiteDatabase.CONFLICT_IGNORE, values)
    }

    /** Same "|" format as Converters.fromList. */
    private fun List<String>.joined() = Converters().fromList(this)

    private fun Boolean.asInt() = if (this) 1 else 0

    private fun UserEntity.values() = ContentValues().apply {
        put("id", id); put("fullName", fullName); put("email", email); put("passwordHash", passwordHash)
        put("accountType", accountType); put("phone", phone); put("city", city); put("avatarUrl", avatarUrl)
        put("createdAt", createdAt)
    }

    private fun CompanyEntity.values() = ContentValues().apply {
        put("id", id); put("userId", userId); put("name", name); put("city", city)
        put("about", about); put("logoUrl", logoUrl); put("rating", rating)
    }

    private fun SkillEntity.values() = ContentValues().apply {
        put("id", id); put("name", name); put("category", category)
    }

    private fun ServiceProviderEntity.values() = ContentValues().apply {
        put("id", id); put("userId", userId); put("title", title); put("bio", bio); put("city", city)
        put("experienceYears", experienceYears); put("startingPrice", startingPrice); put("rating", rating)
        put("reviewCount", reviewCount); put("completionRate", completionRate); put("coverUrl", coverUrl)
        put("isVerified", isVerified.asInt())
    }

    private fun ProviderSkillCrossRef.values() = ContentValues().apply {
        put("providerId", providerId); put("skillId", skillId)
    }

    private fun PortfolioItemEntity.values() = ContentValues().apply {
        put("id", id); put("providerId", providerId); put("title", title); put("imageUrl", imageUrl)
        put("createdAt", createdAt)
    }

    private fun ServicePackageEntity.values() = ContentValues().apply {
        put("id", id); put("providerId", providerId); put("title", title); put("price", price)
        put("deliveryDays", deliveryDays); put("inclusions", inclusions.joined())
    }

    private fun OpportunityEntity.values() = ContentValues().apply {
        put("id", id); put("companyId", companyId); put("title", title); put("category", category)
        put("description", description); put("requirements", requirements)
        put("requiredSkills", requiredSkills.joined()); put("workMode", workMode); put("city", city)
        put("budgetMin", budgetMin); put("budgetMax", budgetMax); put("deadline", deadline)
        put("status", status); put("createdAt", createdAt)
    }

    private fun ApplicationEntity.values() = ContentValues().apply {
        put("id", id); put("opportunityId", opportunityId); put("providerId", providerId)
        put("coverMessage", coverMessage); put("priceOffer", priceOffer); put("durationDays", durationDays)
        put("matchScore", matchScore); put("status", status); put("updatedAt", updatedAt)
    }

    private fun SavedOpportunityCrossRef.values() = ContentValues().apply {
        put("userId", userId); put("opportunityId", opportunityId); put("savedAt", savedAt)
    }

    private fun SavedProviderCrossRef.values() = ContentValues().apply {
        put("userId", userId); put("providerId", providerId); put("savedAt", savedAt)
    }

    private fun ProjectRequestEntity.values() = ContentValues().apply {
        put("id", id); put("seekerId", seekerId); put("providerId", providerId); put("packageId", packageId)
        put("details", details); put("preferredDate", preferredDate); put("contactMethod", contactMethod)
        put("totalAmount", totalAmount); put("paymentMethod", paymentMethod); put("paymentStatus", paymentStatus)
        put("status", status); put("createdAt", createdAt)
    }

    private fun ReviewEntity.values() = ContentValues().apply {
        put("id", id); put("requestId", requestId); put("reviewerId", reviewerId); put("providerId", providerId)
        put("rating", rating); put("comment", comment); put("createdAt", createdAt)
    }

    private fun NotificationEntity.values() = ContentValues().apply {
        put("id", id); put("userId", userId); put("type", type); put("title", title); put("body", body)
        put("relatedId", relatedId); put("isRead", isRead.asInt()); put("createdAt", createdAt)
    }
}
