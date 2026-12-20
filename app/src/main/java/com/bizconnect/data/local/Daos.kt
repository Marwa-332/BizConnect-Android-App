// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// DAOs from the Room plan (M3-A section 6), extended for every screen.
// Flow queries update the UI automatically after any insert / update / delete.
// Functions used by CompanyDataStore (company screens) are kept with the same names.

private const val PROVIDER_COLUMNS =
    "sp.*, u.fullName AS name, " +
        "(SELECT s.category FROM provider_skill ps INNER JOIN skill s ON s.id = ps.skillId " +
        "WHERE ps.providerId = sp.id ORDER BY s.id LIMIT 1) AS category"

private const val OPPORTUNITY_COLUMNS = "o.*, c.name AS companyName"

private const val ORDER_COLUMNS =
    "pr.*, u.fullName AS providerName, pk.title AS packageTitle, " +
        "EXISTS (SELECT 1 FROM review r WHERE r.requestId = pr.id) AS reviewed"

private const val ORDER_JOINS =
    "FROM project_request pr " +
        "INNER JOIN service_provider p ON p.id = pr.providerId " +
        "INNER JOIN user u ON u.id = p.userId " +
        "INNER JOIN service_package pk ON pk.id = pr.packageId"

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(users: List<UserEntity>)

    @Query("SELECT * FROM user WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): UserEntity?

    @Query("SELECT * FROM user WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): UserEntity?

    @Query("SELECT * FROM user WHERE id = :id LIMIT 1")
    fun observe(id: Long): Flow<UserEntity?>

    @Query("UPDATE user SET accountType = :type WHERE id = :id")
    suspend fun updateAccountType(id: Long, type: String)

    @Query("UPDATE user SET passwordHash = :hash WHERE id = :id")
    suspend fun updatePassword(id: Long, hash: String)

    @Query("UPDATE user SET fullName = :fullName, city = :city, phone = :phone WHERE id = :id")
    suspend fun updateProfile(id: Long, fullName: String, city: String?, phone: String?)
}

@Dao
interface ServiceProviderDao {
    /** Used by SearchProvidersUseCase (M2 walk-through step 4). */
    @Query(
        "SELECT * FROM service_provider " +
            "WHERE (title LIKE '%' || :query || '%' OR city LIKE '%' || :query || '%') " +
            "AND startingPrice BETWEEN :minPrice AND :maxPrice " +
            "AND rating >= :minRating " +
            "ORDER BY rating DESC"
    )
    fun search(query: String, minPrice: Double, maxPrice: Double, minRating: Double): Flow<List<ServiceProviderEntity>>

    /** Service Providers list: only providers that offer at least one package, searched by name, title or city. */
    @Query(
        "SELECT $PROVIDER_COLUMNS FROM service_provider sp INNER JOIN user u ON u.id = sp.userId " +
            "WHERE EXISTS (SELECT 1 FROM service_package pk WHERE pk.providerId = sp.id) " +
            "AND (u.fullName LIKE '%' || :query || '%' OR sp.title LIKE '%' || :query || '%' OR sp.city LIKE '%' || :query || '%') " +
            "AND sp.startingPrice BETWEEN :minPrice AND :maxPrice " +
            "AND sp.rating >= :minRating " +
            "ORDER BY sp.rating DESC"
    )
    fun searchWithDetails(query: String, minPrice: Double, maxPrice: Double, minRating: Double): Flow<List<ProviderWithUser>>

    @Query("SELECT $PROVIDER_COLUMNS FROM service_provider sp INNER JOIN user u ON u.id = sp.userId WHERE sp.id = :id")
    fun observeWithDetails(id: Long): Flow<ProviderWithUser?>

    @Query("SELECT $PROVIDER_COLUMNS FROM service_provider sp INNER JOIN user u ON u.id = sp.userId WHERE sp.id IN (:ids)")
    fun observeManyWithDetails(ids: List<Long>): Flow<List<ProviderWithUser>>

    @Query("SELECT * FROM service_provider WHERE id = :id")
    fun observe(id: Long): Flow<ServiceProviderEntity?>

    @Query("SELECT * FROM service_provider WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ServiceProviderEntity?

    @Query("SELECT * FROM service_provider WHERE userId = :userId LIMIT 1")
    suspend fun getByUserId(userId: Long): ServiceProviderEntity?

    // Use IGNORE instead of REPLACE to prevent deleting parent rows and triggering ON DELETE CASCADE on applications
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(providers: List<ServiceProviderEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(provider: ServiceProviderEntity): Long

    @Query("UPDATE service_provider SET title = :title, city = :city, bio = :bio WHERE id = :id")
    suspend fun updateProfile(id: Long, title: String, city: String, bio: String?)

    /** Adds one review to the stored average (rating is kept to one decimal). */
    @Query(
        "UPDATE service_provider SET " +
            "rating = ROUND((rating * reviewCount + :newRating) * 1.0 / (reviewCount + 1), 1), " +
            "reviewCount = reviewCount + 1 WHERE id = :id"
    )
    suspend fun addRating(id: Long, newRating: Int)

    // ---- Saved providers (Seeker) ----
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun saveProvider(ref: SavedProviderCrossRef)

    @Query("DELETE FROM saved_provider WHERE userId = :userId AND providerId = :providerId")
    suspend fun unsaveProvider(userId: Long, providerId: Long)

    @Query("SELECT providerId FROM saved_provider WHERE userId = :userId")
    fun observeSavedIds(userId: Long): Flow<List<Long>>

    @Query(
        "SELECT $PROVIDER_COLUMNS FROM service_provider sp INNER JOIN user u ON u.id = sp.userId " +
            "INNER JOIN saved_provider sv ON sv.providerId = sp.id WHERE sv.userId = :userId ORDER BY sv.savedAt DESC"
    )
    fun observeSaved(userId: Long): Flow<List<ProviderWithUser>>
}

@Dao
interface SkillDao {
    @Query("SELECT * FROM skill ORDER BY id")
    fun observeAll(): Flow<List<SkillEntity>>

    @Query("SELECT s.* FROM skill s INNER JOIN provider_skill ps ON ps.skillId = s.id WHERE ps.providerId = :providerId ORDER BY s.id")
    fun observeForProvider(providerId: Long): Flow<List<SkillEntity>>

    @Query("SELECT s.* FROM skill s INNER JOIN provider_skill ps ON ps.skillId = s.id WHERE ps.providerId = :providerId ORDER BY s.id")
    suspend fun getForProvider(providerId: Long): List<SkillEntity>

    @Query("SELECT * FROM skill WHERE name IN (:names)")
    suspend fun getByNames(names: List<String>): List<SkillEntity>

    @Query("DELETE FROM provider_skill WHERE providerId = :providerId")
    suspend fun clearProviderSkills(providerId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addProviderSkills(refs: List<ProviderSkillCrossRef>)
}

@Dao
interface ServicePackageDao {
    @Query("SELECT * FROM service_package ORDER BY price")
    fun observeAll(): Flow<List<ServicePackageEntity>>

    @Query("SELECT * FROM service_package WHERE providerId = :providerId ORDER BY price")
    fun observeForProvider(providerId: Long): Flow<List<ServicePackageEntity>>

    @Query("SELECT * FROM service_package WHERE providerId = :providerId ORDER BY price LIMIT 1")
    suspend fun getBasic(providerId: Long): ServicePackageEntity?
}

@Dao
interface PortfolioDao {
    @Query("SELECT * FROM portfolio_item WHERE providerId = :providerId ORDER BY createdAt DESC")
    fun observeForProvider(providerId: Long): Flow<List<PortfolioItemEntity>>

    @Insert
    suspend fun insert(item: PortfolioItemEntity): Long

    @Query("DELETE FROM portfolio_item WHERE id = :id AND providerId = :providerId")
    suspend fun delete(id: Long, providerId: Long): Int
}

@Dao
interface OpportunityDao {
    @Query("SELECT * FROM opportunity WHERE status = 'ACTIVE' ORDER BY createdAt DESC")
    fun getActive(): Flow<List<OpportunityEntity>>

    /** Explore / Provider Home: active opportunities with the company name. */
    @Query(
        "SELECT $OPPORTUNITY_COLUMNS FROM opportunity o INNER JOIN company c ON c.id = o.companyId " +
            "WHERE o.status = 'ACTIVE' ORDER BY o.createdAt DESC"
    )
    fun observeActiveWithCompany(): Flow<List<OpportunityWithCompany>>

    /** All opportunities (any status), used to show the opportunity behind each application. */
    @Query("SELECT $OPPORTUNITY_COLUMNS FROM opportunity o INNER JOIN company c ON c.id = o.companyId")
    fun observeAllWithCompany(): Flow<List<OpportunityWithCompany>>

    @Query("SELECT $OPPORTUNITY_COLUMNS FROM opportunity o INNER JOIN company c ON c.id = o.companyId WHERE o.id = :id")
    fun observeWithCompany(id: Long): Flow<OpportunityWithCompany?>

    @Query("SELECT * FROM opportunity WHERE companyId = :companyId ORDER BY createdAt DESC")
    fun getByCompany(companyId: Long): Flow<List<OpportunityEntity>>

    @Query("SELECT * FROM opportunity WHERE companyId = :companyId ORDER BY createdAt DESC")
    suspend fun getByCompanyDirect(companyId: Long): List<OpportunityEntity>

    @Query("SELECT * FROM opportunity WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): OpportunityEntity?

    // Close only an active opportunity owned by the given company.
    @Query(
        "UPDATE opportunity SET status = 'CLOSED' " +
            "WHERE id = :id AND companyId = :companyId AND status = 'ACTIVE'"
    )
    suspend fun closeOpportunity(id: Long, companyId: Long): Int

    @Query("UPDATE opportunity SET status = 'PAUSED' WHERE id = :id AND companyId = :companyId AND status = 'ACTIVE'")
    suspend fun pauseOpportunity(id: Long, companyId: Long): Int

    @Query("UPDATE opportunity SET status = 'ACTIVE' WHERE id = :id AND companyId = :companyId AND status = 'PAUSED'")
    suspend fun resumeOpportunity(id: Long, companyId: Long): Int
    @Query(
        "UPDATE opportunity SET status = 'ACTIVE' " +
            "WHERE id = :id AND companyId = :companyId AND status = 'DRAFT'"
    )
    suspend fun publishDraft(id: Long, companyId: Long): Int

    @Query(
        "DELETE FROM opportunity " +
            "WHERE id = :id AND companyId = :companyId AND status = 'DRAFT' " +
            "AND NOT EXISTS (SELECT 1 FROM application WHERE opportunityId = :id)"
    )
    suspend fun deleteDraft(id: Long, companyId: Long): Int

    @Update
    suspend fun updateOpportunity(opportunity: OpportunityEntity): Int

    // Use IGNORE instead of REPLACE to prevent deleting parent rows and triggering ON DELETE CASCADE on applications
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(opportunity: OpportunityEntity): Long

    // ---- Saved opportunities (Provider) ----
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun save(ref: SavedOpportunityCrossRef)

    @Query("DELETE FROM saved_opportunity WHERE userId = :userId AND opportunityId = :opportunityId")
    suspend fun unsave(userId: Long, opportunityId: Long)

    @Query("SELECT opportunityId FROM saved_opportunity WHERE userId = :userId")
    fun observeSavedIds(userId: Long): Flow<List<Long>>

    @Query(
        "SELECT $OPPORTUNITY_COLUMNS FROM opportunity o INNER JOIN company c ON c.id = o.companyId " +
            "INNER JOIN saved_opportunity so ON so.opportunityId = o.id " +
            "WHERE so.userId = :userId ORDER BY so.savedAt DESC"
    )
    fun observeSaved(userId: Long): Flow<List<OpportunityWithCompany>>
}

@Dao
interface ApplicationDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(application: ApplicationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(applications: List<ApplicationEntity>)

    @Query("SELECT * FROM application ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<ApplicationEntity>>

    @Query("SELECT * FROM application ORDER BY updatedAt DESC")
    suspend fun getAllDirect(): List<ApplicationEntity>

    @Query("SELECT * FROM application WHERE opportunityId = :opportunityId ORDER BY updatedAt DESC")
    fun getByOpportunity(opportunityId: Long): Flow<List<ApplicationEntity>>

    @Query("SELECT * FROM application WHERE providerId = :providerId ORDER BY updatedAt DESC")
    fun getByProvider(providerId: Long): Flow<List<ApplicationEntity>>

    @Query("SELECT * FROM application WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<ApplicationEntity?>

    @Query("SELECT * FROM application WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ApplicationEntity?

    @Query("SELECT * FROM application WHERE opportunityId = :opportunityId AND providerId = :providerId LIMIT 1")
    suspend fun getFor(opportunityId: Long, providerId: Long): ApplicationEntity?

    @Query("DELETE FROM application WHERE opportunityId = :opportunityId AND providerId = :providerId")
    suspend fun deleteFor(opportunityId: Long, providerId: Long)

    @Query("UPDATE application SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String): Int
}

@Dao
interface CompanyDao {
    @Query("SELECT * FROM company WHERE id = :id LIMIT 1")
    fun observe(id: Long): Flow<CompanyEntity?>

    @Query("SELECT * FROM company WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CompanyEntity?

    @Query("SELECT * FROM company WHERE userId = :userId LIMIT 1")
    suspend fun getByUserId(userId: Long): CompanyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(company: CompanyEntity)

    @Query("UPDATE company SET name = :name, city = :city, about = :about WHERE id = :id")
    suspend fun updateCompany(id: Long, name: String, city: String, about: String)
}

@Dao
interface ProjectRequestDao {
    @Insert
    suspend fun insert(request: ProjectRequestEntity): Long

    @Query("SELECT * FROM project_request WHERE seekerId = :seekerId ORDER BY createdAt DESC")
    fun getBySeeker(seekerId: Long): Flow<List<ProjectRequestEntity>>

    /** My Orders: the seeker's orders with provider name and package title. */
    @Query("SELECT $ORDER_COLUMNS $ORDER_JOINS WHERE pr.seekerId = :seekerId ORDER BY pr.createdAt DESC")
    fun observeOrders(seekerId: Long): Flow<List<OrderRow>>

    @Query("SELECT $ORDER_COLUMNS $ORDER_JOINS WHERE pr.id = :id")
    fun observeOrder(id: Long): Flow<OrderRow?>

    /** A completed order of this seeker with this provider that has no review yet (needed to add a review). */
    @Query(
        "SELECT * FROM project_request WHERE seekerId = :seekerId AND providerId = :providerId " +
            "AND status = 'COMPLETED' AND NOT EXISTS (SELECT 1 FROM review r WHERE r.requestId = project_request.id) " +
            "ORDER BY createdAt DESC LIMIT 1"
    )
    suspend fun getReviewable(seekerId: Long, providerId: Long): ProjectRequestEntity?

    @Query("UPDATE project_request SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)
}

@Dao
interface ReviewDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(review: ReviewEntity): Long

    @Query("SELECT * FROM review WHERE providerId = :providerId ORDER BY createdAt DESC")
    fun getByProvider(providerId: Long): Flow<List<ReviewEntity>>

    @Query(
        "SELECT r.*, u.fullName AS authorName FROM review r INNER JOIN user u ON u.id = r.reviewerId " +
            "WHERE r.providerId = :providerId ORDER BY r.createdAt DESC"
    )
    fun observeWithAuthor(providerId: Long): Flow<List<ReviewWithAuthor>>
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notification WHERE userId = :userId ORDER BY createdAt DESC")
    fun getForUser(userId: Long): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notification WHERE userId = :userId AND isRead = 0")
    fun observeUnreadCount(userId: Long): Flow<Int>

    @Insert
    suspend fun insert(notification: NotificationEntity): Long

    @Query("UPDATE notification SET isRead = 1 WHERE id = :id AND userId = :userId")
    suspend fun markRead(id: Long, userId: Long)

    @Query("UPDATE notification SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllRead(userId: Long)
}
