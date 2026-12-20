// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.repository

import androidx.room.withTransaction
import com.bizconnect.data.local.ApplicationEntity
import com.bizconnect.data.local.BizConnectDatabase
import com.bizconnect.data.local.CompanyEntity
import com.bizconnect.data.local.DemoAccounts
import com.bizconnect.data.local.NotificationEntity
import com.bizconnect.data.local.OpportunityWithCompany
import com.bizconnect.data.local.PasswordHasher
import com.bizconnect.data.local.PortfolioItemEntity
import com.bizconnect.data.local.ProjectRequestEntity
import com.bizconnect.data.local.ProviderSkillCrossRef
import com.bizconnect.data.local.ReviewEntity
import com.bizconnect.data.local.SavedOpportunityCrossRef
import com.bizconnect.data.local.SavedProviderCrossRef
import com.bizconnect.data.local.ServiceProviderEntity
import com.bizconnect.data.local.SkillEntity
import com.bizconnect.data.local.UserEntity
import com.bizconnect.data.settings.AppLanguage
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
import com.bizconnect.domain.repository.ApplicationRepository
import com.bizconnect.domain.repository.AuthRepository
import com.bizconnect.domain.repository.NotificationRepository
import com.bizconnect.domain.repository.OpportunityRepository
import com.bizconnect.domain.repository.OrderRepository
import com.bizconnect.domain.repository.ProviderProfileRepository
import com.bizconnect.domain.repository.ServiceProviderRepository
import com.bizconnect.domain.usecase.MatchCalculator
import com.bizconnect.domain.usecase.PriceCalculator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

// Room implementations of the domain repositories. Created once in AppContainer (BizConnectApp.kt).
// The logged-in account comes from SessionManager, so screens never pass user ids around.

private fun now() = System.currentTimeMillis()

/** Emits again when the app language changes, so dates and "منذ…" texts are re-formatted. */
private fun <T> Flow<T>.withLanguage(): Flow<T> = combine(this, AppLanguage.isArabicFlow) { value, _ -> value }

// ───────────────────────── Auth ─────────────────────────

class RoomAuthRepository(
    private val db: BizConnectDatabase,
    private val session: SessionManager
) : AuthRepository {

    private val users = db.userDao()

    override suspend fun login(email: String, password: String): AuthResult {
        val user = users.getByEmail(email.trim().lowercase()) ?: return AuthResult.InvalidCredentials
        if (!PasswordHasher.matches(password, user.passwordHash)) return AuthResult.InvalidCredentials
        signIn(user)
        return AuthResult.Success(user.toDomain())
    }

    override suspend fun signUp(fullName: String, email: String, password: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        if (users.getByEmail(cleanEmail) != null) return AuthResult.EmailAlreadyUsed
        // The account type is chosen on the next screen (Account Type); it starts as SEEKER.
        val user = UserEntity(
            fullName = fullName.trim(),
            email = cleanEmail,
            passwordHash = PasswordHasher.hash(password),
            accountType = AccountType.SEEKER.name,
            createdAt = now()
        )
        val id = users.insert(user)
        session.signIn(AccountType.SEEKER, id)
        return AuthResult.Success(user.copy(id = id).toDomain())
    }

    override suspend fun emailExists(email: String): Boolean =
        users.getByEmail(email.trim().lowercase()) != null

    override suspend fun setAccountType(type: AccountType) {
        val user = users.getById(session.activeUserId.value) ?: return
        db.withTransaction {
            users.updateAccountType(user.id, type.name)
            when (type) {
                AccountType.PROVIDER -> {
                    val providerId = db.serviceProviderDao().getByUserId(user.id)?.id
                        ?: db.serviceProviderDao().insert(
                            ServiceProviderEntity(userId = user.id, title = "", city = user.city.orEmpty(), startingPrice = 0.0)
                        )
                    session.signIn(type, user.id, providerId)
                }
                AccountType.COMPANY -> {
                    if (db.companyDao().getByUserId(user.id) == null) {
                        db.companyDao().insertOrUpdate(CompanyEntity(userId = user.id, name = user.fullName, city = user.city.orEmpty()))
                    }
                    session.signIn(type, user.id, db.companyDao().getByUserId(user.id)?.id)
                }
                AccountType.SEEKER -> session.signIn(type, user.id)
            }
        }
    }

    override suspend fun useDemoAccount(type: AccountType) {
        when (type) {
            AccountType.PROVIDER -> session.signIn(type, DemoAccounts.PROVIDER_USER_ID, DemoAccounts.PROVIDER_ID)
            AccountType.SEEKER -> session.signIn(type, DemoAccounts.SEEKER_USER_ID)
            AccountType.COMPANY -> session.signIn(type, DemoAccounts.COMPANY_USER_ID, DemoAccounts.COMPANY_ID)
        }
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Boolean {
        val user = users.getById(session.activeUserId.value) ?: return false
        if (!PasswordHasher.matches(currentPassword, user.passwordHash)) return false
        users.updatePassword(user.id, PasswordHasher.hash(newPassword))
        return true
    }

    override suspend fun resetPassword(email: String, newPassword: String): Boolean {
        val user = users.getByEmail(email.trim().lowercase()) ?: return false
        users.updatePassword(user.id, PasswordHasher.hash(newPassword))
        return true
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeCurrentUser(): Flow<UserProfile?> =
        session.activeUserId.flatMapLatest { id -> users.observe(id) }.map { it?.toDomain() }

    override suspend fun updateProfile(fullName: String, city: String?, phone: String?) {
        users.updateProfile(session.activeUserId.value, fullName.trim(), city?.trim(), phone?.trim())
    }

    override fun logout() = session.signOut()

    private suspend fun signIn(user: UserEntity) {
        val type = runCatching { AccountType.valueOf(user.accountType) }.getOrDefault(AccountType.SEEKER)
        val roleId = when (type) {
            AccountType.PROVIDER -> db.serviceProviderDao().getByUserId(user.id)?.id
            AccountType.COMPANY -> db.companyDao().getByUserId(user.id)?.id
            AccountType.SEEKER -> null
        }
        session.signIn(type, user.id, roleId)
    }
}

// ───────────────────────── Service Provider side ─────────────────────────

/** What the match % needs to know about the logged-in provider. */
private data class ProviderContext(val skills: List<SkillEntity>, val city: String?)

private fun BizConnectDatabase.providerContext(providerId: Long): Flow<ProviderContext> =
    combine(skillDao().observeForProvider(providerId), serviceProviderDao().observe(providerId)) { skills, provider ->
        ProviderContext(skills, provider?.city)
    }

private fun OpportunityWithCompany.matchFor(context: ProviderContext): Int = MatchCalculator.percent(
    requiredSkills = opportunity.requiredSkills,
    providerSkills = context.skills.map { it.name },
    workMode = opportunity.workMode,
    opportunityCity = opportunity.city,
    providerCity = context.city,
    opportunityCategory = opportunity.category,
    providerCategories = context.skills.map { it.category }.toSet()
)

private fun OpportunityWithCompany.toDomainFor(context: ProviderContext): Opportunity = toDomain(matchFor(context))

class RoomOpportunityRepository(
    private val db: BizConnectDatabase,
    private val session: SessionManager
) : OpportunityRepository {

    private val dao = db.opportunityDao()

    override fun getOpportunities(category: String?): Flow<List<Opportunity>> =
        combine(dao.observeActiveWithCompany().withLanguage(), db.providerContext(session.providerId)) { rows, context ->
            rows.filter { category == null || category == "الكل" || it.opportunity.category == category }
                .map { it.toDomainFor(context) }
        }

    override fun observeOpportunity(id: Long): Flow<Opportunity?> =
        combine(dao.observeWithCompany(id).withLanguage(), db.providerContext(session.providerId)) { row, context ->
            row?.toDomainFor(context)
        }

    override fun observeSavedIds(): Flow<Set<Long>> = dao.observeSavedIds(session.providerUserId).map { it.toSet() }

    override fun observeSaved(): Flow<List<Opportunity>> =
        combine(dao.observeSaved(session.providerUserId).withLanguage(), db.providerContext(session.providerId)) { rows, context ->
            rows.map { it.toDomainFor(context) }
        }

    override suspend fun toggleSaved(opportunityId: Long) {
        val userId = session.providerUserId
        if (opportunityId in observeSavedIds().first()) dao.unsave(userId, opportunityId)
        else dao.save(SavedOpportunityCrossRef(userId, opportunityId, now()))
    }
}

class RoomApplicationRepository(
    private val db: BizConnectDatabase,
    private val session: SessionManager
) : ApplicationRepository {

    override fun observeMyApplications(): Flow<List<JobApplication>> = combine(
        db.applicationDao().getByProvider(session.providerId).withLanguage(),
        db.opportunityDao().observeAllWithCompany(),
        db.providerContext(session.providerId)
    ) { applications, opportunities, context ->
        val byId = opportunities.associateBy { it.opportunity.id }
        applications.mapNotNull { application ->
            val opportunity = byId[application.opportunityId] ?: return@mapNotNull null
            JobApplication(
                opportunity = opportunity.toDomainFor(context),
                status = application.status.toApplicationStatus(),
                updated = application.updatedAt.toTimeAgo(),
                id = application.id,
                coverLetter = application.coverMessage,
                priceOffer = application.priceOffer.toInt(),
                durationDays = application.durationDays
            )
        }
    }

    override fun observeApplicationFor(opportunityId: Long): Flow<JobApplication?> =
        observeMyApplications().map { list -> list.firstOrNull { it.opportunity.id == opportunityId } }

    override suspend fun submit(opportunityId: Long, coverLetter: String, priceOffer: Int, durationDays: Int): Long {
        val providerId = session.providerId
        return db.withTransaction {
            val opportunity = db.opportunityDao().getById(opportunityId) ?: error("Opportunity $opportunityId not found")
            check(opportunity.status == "ACTIVE") {
                "Applications are only allowed for active opportunities."
            }
            val company = db.companyDao().getById(opportunity.companyId)
            val provider = db.serviceProviderDao().getById(providerId)
            val skills = db.skillDao().getForProvider(providerId)
            val match = OpportunityWithCompany(opportunity, company?.name.orEmpty())
                .matchFor(ProviderContext(skills, provider?.city))

            // One application per opportunity: a new one replaces the old one.
            db.applicationDao().deleteFor(opportunityId, providerId)
            val id = db.applicationDao().insert(
                ApplicationEntity(
                    opportunityId = opportunityId,
                    providerId = providerId,
                    coverMessage = coverLetter.trim(),
                    priceOffer = priceOffer.toDouble(),
                    durationDays = durationDays,
                    matchScore = match,
                    updatedAt = now()
                )
            )
            val notifications = db.notificationDao()
            notifications.insert(
                NotificationEntity(
                    userId = session.providerUserId, type = "APPLICATION", title = "تم إرسال طلبك",
                    body = "وصل طلبك إلى ${company?.name.orEmpty()} وهو الآن قيد المراجعة.", relatedId = id, createdAt = now()
                )
            )
            if (company != null) {
                val providerName = provider?.let { db.userDao().getById(it.userId)?.fullName }.orEmpty()
                notifications.insert(
                    NotificationEntity(
                        userId = company.userId, type = "APPLICATION", title = "متقدم جديد",
                        body = "تقدم $providerName على فرصة ${opportunity.title}.", relatedId = id, createdAt = now()
                    )
                )
            }
            id
        }
    }
}

class RoomProviderProfileRepository(
    private val db: BizConnectDatabase,
    private val session: SessionManager
) : ProviderProfileRepository {

    override fun observeMyProfile(): Flow<ServiceProvider?> = combine(
        db.serviceProviderDao().observeWithDetails(session.providerId),
        db.servicePackageDao().observeForProvider(session.providerId)
    ) { provider, packages -> provider?.toDomain(packages.firstOrNull()) }

    override fun observeMySkills(): Flow<List<Skill>> =
        db.skillDao().observeForProvider(session.providerId).map { list -> list.map { it.toDomain() } }

    override fun observeAllSkills(): Flow<List<Skill>> =
        db.skillDao().observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun setMySkills(skillNames: List<String>) {
        val providerId = session.providerId
        db.withTransaction {
            val skills = db.skillDao().getByNames(skillNames)
            db.skillDao().clearProviderSkills(providerId)
            db.skillDao().addProviderSkills(skills.map { ProviderSkillCrossRef(providerId, it.id) })
        }
    }

    override suspend fun updateMyProfile(title: String, city: String, bio: String) {
        db.serviceProviderDao().updateProfile(session.providerId, title.trim(), city.trim(), bio.trim().ifEmpty { null })
    }

    override fun observeMyPortfolio(): Flow<List<PortfolioWork>> =
        db.portfolioDao().observeForProvider(session.providerId).map { list -> list.map { it.toDomain() } }

    override suspend fun addPortfolioWork(title: String, imageKey: String) {
        db.portfolioDao().insert(
            PortfolioItemEntity(providerId = session.providerId, title = title.trim(), imageUrl = imageKey, createdAt = now())
        )
    }

    override suspend fun deletePortfolioWork(id: Long) {
        db.portfolioDao().delete(id, session.providerId)
    }
}

// ───────────────────────── Service Seeker side ─────────────────────────

class RoomServiceProviderRepository(
    private val db: BizConnectDatabase,
    private val session: SessionManager
) : ServiceProviderRepository {

    private val dao = db.serviceProviderDao()

    override fun searchProviders(query: String, filter: ProviderFilter): Flow<List<ServiceProvider>> {
        val maxPrice = if (filter.maxPrice == Int.MAX_VALUE) Double.MAX_VALUE else filter.maxPrice.toDouble()
        return combine(
            dao.searchWithDetails(query.trim(), filter.minPrice.toDouble(), maxPrice, filter.minRating),
            db.servicePackageDao().observeAll()
        ) { rows, packages ->
            val basicByProvider = packages.groupBy { it.providerId }.mapValues { (_, list) -> list.minByOrNull { it.price } }
            rows.map { it.toDomain(basicByProvider[it.provider.id]) }
                .filter { filter.category == null || filter.category == "الكل" || it.category == filter.category }
                .filter { filter.city == null || it.city == filter.city }
        }
    }

    override fun observeProvider(id: Long): Flow<ServiceProvider?> =
        combine(dao.observeWithDetails(id), db.servicePackageDao().observeForProvider(id)) { provider, packages ->
            provider?.toDomain(packages.firstOrNull())
        }

    override fun observePackages(providerId: Long): Flow<List<ServicePackage>> =
        db.servicePackageDao().observeForProvider(providerId).map { list -> list.map { it.toDomain() } }

    override fun observeReviews(providerId: Long): Flow<List<Review>> =
        db.reviewDao().observeWithAuthor(providerId).withLanguage().map { list -> list.map { it.toDomain() } }

    override fun observeSavedIds(): Flow<Set<Long>> = dao.observeSavedIds(session.seekerUserId).map { it.toSet() }

    override fun observeSaved(): Flow<List<ServiceProvider>> =
        combine(dao.observeSaved(session.seekerUserId), db.servicePackageDao().observeAll()) { rows, packages ->
            rows.map { row -> row.toDomain(packages.filter { it.providerId == row.provider.id }.minByOrNull { it.price }) }
        }

    override suspend fun toggleSaved(providerId: Long) {
        val userId = session.seekerUserId
        if (providerId in observeSavedIds().first()) dao.unsaveProvider(userId, providerId)
        else dao.saveProvider(SavedProviderCrossRef(userId, providerId, now()))
    }

    override suspend fun addReview(providerId: Long, rating: Int, comment: String): Boolean {
        val seekerId = session.seekerUserId
        return db.withTransaction {
            val order = db.projectRequestDao().getReviewable(seekerId, providerId) ?: return@withTransaction false
            val stars = rating.coerceIn(1, 5)
            db.reviewDao().insert(
                ReviewEntity(
                    requestId = order.id, reviewerId = seekerId, providerId = providerId,
                    rating = stars, comment = comment.trim().ifEmpty { null }, createdAt = now()
                )
            )
            dao.addRating(providerId, stars)
            dao.getById(providerId)?.let { provider ->
                db.notificationDao().insert(
                    NotificationEntity(
                        userId = provider.userId, type = "SYSTEM", title = "تقييم جديد",
                        body = reviewNotificationBody(
                            reviewer = db.userDao().getById(seekerId)?.fullName,
                            stars = stars,
                            comment = comment.trim(),
                            orderCode = orderCode(order.id)
                        ),
                        relatedId = order.id, createdAt = now()
                    )
                )
            }
            true
        }
    }

    override fun observeCandidate(providerId: Long): Flow<Candidate?> =
        combine(
            dao.observeWithDetails(providerId),
            db.applicationDao().getByProvider(providerId),
            db.skillDao().observeForProvider(providerId)
        ) { provider, applications, skills ->
            provider?.let {
                Candidate(
                    id = it.provider.id,
                    name = it.name,
                    title = it.provider.title,
                    experienceYears = it.provider.experienceYears,
                    matchPercent = applications.maxOfOrNull { a -> a.matchScore } ?: 0,
                    bio = it.provider.bio.orEmpty(),
                    skills = skills.map { skill -> skill.name }
                )
            }
        }
}

class RoomOrderRepository(
    private val db: BizConnectDatabase,
    private val session: SessionManager
) : OrderRepository {

    private val dao = db.projectRequestDao()

    override fun observeMyOrders(): Flow<List<Order>> =
        dao.observeOrders(session.seekerUserId).withLanguage().map { list -> list.map { it.toDomain() } }

    override fun observeOrder(code: String): Flow<Order?> {
        val id = parseOrderCode(code) ?: return flowOf(null)
        return dao.observeOrder(id).withLanguage().map { it?.toDomain() }
    }

    override suspend fun placeOrder(
        providerId: Long,
        details: String,
        preferredDate: Long,
        contactMethod: String,
        paymentMethod: String
    ): String {
        val seekerId = session.seekerUserId
        return db.withTransaction {
            val basic = db.servicePackageDao().getBasic(providerId) ?: error("Provider $providerId has no package")
            val quote = PriceCalculator.quote(basic.price.toInt())
            val id = dao.insert(
                ProjectRequestEntity(
                    seekerId = seekerId, providerId = providerId, packageId = basic.id, details = details.trim(),
                    preferredDate = preferredDate, contactMethod = contactMethod, totalAmount = quote.total.toDouble(),
                    paymentMethod = paymentMethod, paymentStatus = "PAID", status = "RECEIVED", createdAt = now()
                )
            )
            val code = orderCode(id)
            val notifications = db.notificationDao()
            notifications.insert(
                NotificationEntity(
                    userId = seekerId, type = "ORDER", title = "تم تأكيد طلبك",
                    body = "تم الدفع وإرسال طلب $code إلى مقدم الخدمة.", relatedId = id, createdAt = now()
                )
            )
            db.serviceProviderDao().getById(providerId)?.let { provider ->
                notifications.insert(
                    NotificationEntity(
                        userId = provider.userId, type = "ORDER", title = "طلب خدمة جديد",
                        body = "وصلك طلب $code على باقة ${basic.title}.", relatedId = id, createdAt = now()
                    )
                )
            }
            code
        }
    }
}

// ───────────────────────── Shared ─────────────────────────

class RoomNotificationRepository(
    private val db: BizConnectDatabase,
    private val session: SessionManager
) : NotificationRepository {

    private val dao = db.notificationDao()

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeNotifications(): Flow<List<AppNotification>> =
        session.activeUserId.flatMapLatest { userId -> dao.getForUser(userId) }.withLanguage().map { list -> list.map { it.toDomain() } }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeUnreadCount(): Flow<Int> =
        session.activeUserId.flatMapLatest { userId -> dao.observeUnreadCount(userId) }

    override suspend fun markRead(id: Long) = dao.markRead(id, session.activeUserId.value)

    override suspend fun markAllRead() = dao.markAllRead(session.activeUserId.value)
}

/** Tells the provider who rated, how many stars and what they wrote. */
private fun reviewNotificationBody(reviewer: String?, stars: Int, comment: String, orderCode: String): String {
    val who = reviewer?.takeIf { it.isNotBlank() } ?: "عميل"
    val note = comment.takeIf { it.isNotEmpty() && it != "—" }?.let { " «$it»" }.orEmpty()
    return "قيّمك $who بـ $stars من 5 على طلب $orderCode.$note"
}
