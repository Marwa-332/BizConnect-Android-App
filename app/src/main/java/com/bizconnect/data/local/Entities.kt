// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Room entities = the 14 tables from the Milestone 3-A design (docs/database/schema.md).
// Enums are stored as String; dates as Long (epoch millis).

@Entity(tableName = "user", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val accountType: String,            // PROVIDER / SEEKER / COMPANY
    val phone: String? = null,
    val city: String? = null,
    val avatarUrl: String? = null,
    val createdAt: Long
)

@Entity(
    tableName = "service_provider",
    foreignKeys = [ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["userId"], unique = true)]
)
data class ServiceProviderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val title: String,
    val bio: String? = null,
    val city: String,
    val experienceYears: Int = 0,
    val startingPrice: Double,
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val completionRate: Int = 0,
    val coverUrl: String? = null,
    val isVerified: Boolean = false
)

@Entity(
    tableName = "company",
    foreignKeys = [ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["userId"], unique = true)]
)
data class CompanyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val name: String,
    val city: String,
    val about: String? = null,
    val logoUrl: String? = null,
    val rating: Double = 0.0
)

@Entity(tableName = "skill", indices = [Index(value = ["name"], unique = true)])
data class SkillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String
)

@Entity(
    tableName = "provider_skill",
    primaryKeys = ["providerId", "skillId"],
    foreignKeys = [
        ForeignKey(entity = ServiceProviderEntity::class, parentColumns = ["id"], childColumns = ["providerId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = SkillEntity::class, parentColumns = ["id"], childColumns = ["skillId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index(value = ["skillId"])]
)
data class ProviderSkillCrossRef(val providerId: Long, val skillId: Long)

@Entity(
    tableName = "portfolio_item",
    foreignKeys = [ForeignKey(entity = ServiceProviderEntity::class, parentColumns = ["id"], childColumns = ["providerId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["providerId"])]
)
data class PortfolioItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val providerId: Long,
    val title: String,
    val imageUrl: String,
    val createdAt: Long
)

@Entity(
    tableName = "service_package",
    foreignKeys = [ForeignKey(entity = ServiceProviderEntity::class, parentColumns = ["id"], childColumns = ["providerId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["providerId"])]
)
data class ServicePackageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val providerId: Long,
    val title: String,
    val price: Double,
    val deliveryDays: Int,
    val inclusions: List<String>
)

@Entity(
    tableName = "opportunity",
    foreignKeys = [ForeignKey(entity = CompanyEntity::class, parentColumns = ["id"], childColumns = ["companyId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["companyId"])]
)
data class OpportunityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val companyId: Long,
    val title: String,
    val category: String,
    val description: String,
    val requirements: String? = null,
    val requiredSkills: List<String>,
    val workMode: String,               // REMOTE / ONSITE / HYBRID
    val city: String? = null,
    val budgetMin: Double,
    val budgetMax: Double,
    val deadline: Long,
    val status: String = "ACTIVE",     // ACTIVE / DRAFT / CLOSED / PAUSED
    val createdAt: Long
)

@Entity(
    tableName = "application",
    foreignKeys = [
        ForeignKey(entity = OpportunityEntity::class, parentColumns = ["id"], childColumns = ["opportunityId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ServiceProviderEntity::class, parentColumns = ["id"], childColumns = ["providerId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index(value = ["opportunityId", "providerId"], unique = true), Index(value = ["providerId"])]
)
data class ApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val opportunityId: Long,
    val providerId: Long,
    val coverMessage: String,
    val priceOffer: Double,
    val durationDays: Int,
    val matchScore: Int,
    val status: String = "UNDER_REVIEW", // UNDER_REVIEW / INTERVIEW / ACCEPTED / REJECTED
    val updatedAt: Long
)

@Entity(
    tableName = "saved_opportunity",
    primaryKeys = ["userId", "opportunityId"],
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = OpportunityEntity::class, parentColumns = ["id"], childColumns = ["opportunityId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index(value = ["opportunityId"])]
)
data class SavedOpportunityCrossRef(val userId: Long, val opportunityId: Long, val savedAt: Long)

@Entity(
    tableName = "saved_provider",
    primaryKeys = ["userId", "providerId"],
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ServiceProviderEntity::class, parentColumns = ["id"], childColumns = ["providerId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index(value = ["providerId"])]
)
data class SavedProviderCrossRef(val userId: Long, val providerId: Long, val savedAt: Long)

@Entity(
    tableName = "project_request",
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["seekerId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ServiceProviderEntity::class, parentColumns = ["id"], childColumns = ["providerId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = ServicePackageEntity::class, parentColumns = ["id"], childColumns = ["packageId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index(value = ["seekerId"]), Index(value = ["providerId"]), Index(value = ["packageId"])]
)
data class ProjectRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val seekerId: Long,
    val providerId: Long,
    val packageId: Long,
    val details: String,
    val preferredDate: Long,
    val contactMethod: String,          // CHAT / CALL / VIDEO
    val totalAmount: Double,
    val paymentMethod: String,
    val paymentStatus: String = "PENDING", // PENDING / PAID / REFUNDED
    val status: String = "RECEIVED",       // RECEIVED / IN_PROGRESS / DELIVERED / COMPLETED / CANCELLED
    val createdAt: Long
)

@Entity(
    tableName = "review",
    foreignKeys = [
        ForeignKey(entity = ProjectRequestEntity::class, parentColumns = ["id"], childColumns = ["requestId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["reviewerId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ServiceProviderEntity::class, parentColumns = ["id"], childColumns = ["providerId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index(value = ["requestId"], unique = true), Index(value = ["reviewerId"]), Index(value = ["providerId"])]
)
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestId: Long,
    val reviewerId: Long,
    val providerId: Long,
    val rating: Int,                    // 1–5
    val comment: String? = null,
    val createdAt: Long
)

@Entity(
    tableName = "notification",
    foreignKeys = [ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["userId"])]
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val type: String,                   // APPLICATION / MATCH / INTERVIEW / ORDER / SYSTEM
    val title: String,
    val body: String,
    val relatedId: Long? = null,
    val isRead: Boolean = false,
    val createdAt: Long
)
