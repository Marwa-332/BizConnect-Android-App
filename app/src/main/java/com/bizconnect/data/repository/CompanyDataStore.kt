package com.bizconnect.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.room.withTransaction
import com.bizconnect.data.local.ApplicationEntity
import com.bizconnect.data.local.BizConnectDatabase
import com.bizconnect.data.local.OpportunityEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

data class CompanyApplicationItem(
    val id: Long,
    val opportunityId: Long,
    val candidateId: Long,
    var status: String = "قيد المراجعة"
)

data class CompanyOpportunityItem(
    val id: Long,
    val title: String,
    val organization: String,
    val category: String,
    val status: String,
    val applicantCount: Int,
    val createdAt: Long,
    val description: String = "",
    val requirements: String = ""
)

data class CompanyProfileData(
    val name: String = "",
    val title: String = "",
    val location: String = "",
    val description: String = "",
    val opportunitiesCount: Int = 0,
    val rating: String = "—",
    val responseRate: String = ""
)

object CompanyDataStore {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var observedCompanyId: Long? = null
    private var observationJob: Job? = null

    val opportunities = mutableStateListOf<CompanyOpportunityItem>()
    val applications = mutableStateListOf<CompanyApplicationItem>()
    var companyProfile by mutableStateOf(CompanyProfileData())

    var newApplicantAlerts by mutableStateOf(true)
    var interviewReminders by mutableStateOf(true)
    var marketingUpdates by mutableStateOf(false)
    var emailDigest by mutableStateOf(true)

    private fun companyId(context: Context): Long = SessionManager(context).companyId

    private fun preferencesFor(context: Context, id: Long): SharedPreferences =
        context.getSharedPreferences("company_prefs_$id", Context.MODE_PRIVATE)

    fun initialize(context: Context) {
        val appContext = context.applicationContext
        val id = companyId(appContext)
        if (observedCompanyId == id && observationJob?.isActive == true) return

        observationJob?.cancel()
        observedCompanyId = id

        val preferences = preferencesFor(appContext, id)
        val legacy = if (id == 1L) {
            appContext.getSharedPreferences("company_prefs", Context.MODE_PRIVATE)
        } else {
            null
        }
        fun readPreference(key: String, default: Boolean): Boolean =
            preferences.getBoolean(key, legacy?.getBoolean(key, default) ?: default)

        Snapshot.withMutableSnapshot {
            opportunities.clear()
            applications.clear()
            companyProfile = CompanyProfileData(
                name = "", title = "", location = "", description = "",
                opportunitiesCount = 0, rating = "—", responseRate = ""
            )
            newApplicantAlerts = readPreference("newApplicantAlerts", true)
            interviewReminders = readPreference("interviewReminders", true)
            marketingUpdates = readPreference("marketingUpdates", false)
            emailDigest = readPreference("emailDigest", true)
        }

        val db = BizConnectDatabase.get(appContext)
        observationJob = scope.launch {
            val company = db.companyDao().getById(id) ?: return@launch
            companyProfile = companyProfile.copy(
                name = company.name,
                title = preferences.getString(
                    "companyTitle",
                    legacy?.getString("companyTitle", "علامة عطور سعودية") ?: ""
                ).orEmpty(),
                location = company.city,
                description = company.about.orEmpty(),
                rating = company.rating.toString()
            )

            combine(
                db.opportunityDao().getByCompany(id),
                db.applicationDao().getAll()
            ) { roomOpportunities, roomApplications ->
                roomOpportunities to roomApplications
            }.collect { (roomOpportunities, roomApplications) ->
                val ids = roomOpportunities.map { it.id }.toSet()
                val companyApplications = roomApplications.filter { it.opportunityId in ids }
                val counts = companyApplications.groupingBy { it.opportunityId }.eachCount()

                Snapshot.withMutableSnapshot {
                    applications.clear()
                    applications.addAll(companyApplications.map { entity ->
                        CompanyApplicationItem(
                            id = entity.id,
                            opportunityId = entity.opportunityId,
                            candidateId = entity.providerId,
                            status = when (entity.status) {
                                "INTERVIEW" -> "تمت الدعوة لمقابلة"
                                "REJECTED" -> "مرفوض"
                                "ACCEPTED" -> "تم القبول"
                                else -> "قيد المراجعة"
                            }
                        )
                    })
                    opportunities.clear()
                    opportunities.addAll(roomOpportunities.map { entity ->
                        CompanyOpportunityItem(
                            id = entity.id,
                            title = entity.title,
                            organization = companyProfile.name,
                            category = entity.category,
                            status = when (entity.status) {
                                "CLOSED" -> "مغلقة"
                                "DRAFT" -> "مسودة"
                                "PAUSED" -> "موقوفة مؤقتًا"
                                else -> "نشطة"
                            },
                            applicantCount = counts[entity.id] ?: 0,
                            createdAt = entity.createdAt,
                            description = entity.description,
                            requirements = entity.requirements.orEmpty()
                        )
                    })
                }
            }
        }
    }

    suspend fun addOpportunity(
        context: Context,
        title: String,
        category: String,
        workMode: String,
        budget: String,
        deadline: String,
        description: String,
        requirements: String,
        asDraft: Boolean = false
    ): Boolean {
        val db = BizConnectDatabase.get(context.applicationContext)

        val id = companyId(context)
        val company = db.companyDao().getById(id) ?: return false

        val budgetAmounts = budget.split(" - ").map { amount ->
            amount.replace(",", "").substringBefore(" ر.س").trim().toDoubleOrNull()
        }
        val budgetMin = budgetAmounts.getOrNull(0) ?: 2000.0
        val budgetMax = budgetAmounts.getOrNull(1) ?: 5000.0

        val closingDate = deadline.trim().takeIf { it.isNotEmpty() }?.let { date ->
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
            formatter.isLenient = false

            val position = ParsePosition(0)
            val parsedDate = formatter.parse(date, position)
            if (parsedDate == null || position.index != date.length) return false
            parsedDate.time
        } ?: 0L

        // Room generates the ID for the new opportunity.
        val insertedId = db.opportunityDao().insert(
            OpportunityEntity(
                companyId = id,
                title = title.trim(),
                category = category,
                description = description.trim(),
                requirements = requirements.trim(),
                requiredSkills = listOf(category),
                workMode = when (workMode) {
                    "حضوري" -> "ONSITE"
                    "هجين" -> "HYBRID"
                    else -> "REMOTE"
                },
                city = company.city,
                budgetMin = budgetMin,
                budgetMax = budgetMax,
                deadline = closingDate,
                status = if (asDraft) "DRAFT" else "ACTIVE",
                createdAt = System.currentTimeMillis()
            )
        )
        return insertedId != -1L
    }

    suspend fun closeOpportunity(context: Context, opportunityId: Long): Boolean {
        val db = BizConnectDatabase.get(context.applicationContext)
        return db.opportunityDao().closeOpportunity(
            id = opportunityId,
            companyId = companyId(context)
        ) == 1
    }

    suspend fun pauseOpportunity(context: Context, opportunityId: Long): Boolean =
        BizConnectDatabase.get(context.applicationContext)
            .opportunityDao().pauseOpportunity(id = opportunityId, companyId = companyId(context)) == 1

    suspend fun resumeOpportunity(context: Context, opportunityId: Long): Boolean =
        BizConnectDatabase.get(context.applicationContext)
            .opportunityDao().resumeOpportunity(id = opportunityId, companyId = companyId(context)) == 1
    suspend fun publishDraft(context: Context, opportunityId: Long): Boolean {
        val db = BizConnectDatabase.get(context.applicationContext)

        return db.withTransaction {
            val dao = db.opportunityDao()
            val draft = dao.getById(opportunityId)
                ?.takeIf { it.companyId == companyId(context) && it.status == "DRAFT" }
                ?: return@withTransaction false

            if (draft.title.isBlank() || draft.description.isBlank()) {
                return@withTransaction false
            }

            if (draft.deadline != 0L) {
                val zone = ZoneId.systemDefault()
                val closingDay = Instant.ofEpochMilli(draft.deadline)
                    .atZone(zone)
                    .toLocalDate()

                if (closingDay.isBefore(LocalDate.now(zone))) {
                    return@withTransaction false
                }
            }

            dao.publishDraft(
                id = draft.id,
                companyId = draft.companyId
            ) == 1
        }
    }

    suspend fun deleteDraft(context: Context, opportunityId: Long): Boolean {
        val db = BizConnectDatabase.get(context.applicationContext)
        return db.opportunityDao().deleteDraft(
            id = opportunityId,
            companyId = companyId(context)
        ) == 1
    }

    suspend fun loadDraft(context: Context, opportunityId: Long): OpportunityEntity? {
        val db = BizConnectDatabase.get(context.applicationContext)
        return db.opportunityDao().getById(opportunityId)
            ?.takeIf { it.companyId == companyId(context) && it.status == "DRAFT" }
    }

    suspend fun loadCompanyOpportunityDetails(context: Context, opportunityId: Long): OpportunityEntity? =
        BizConnectDatabase.get(context.applicationContext)
            .opportunityDao().getById(opportunityId)
            ?.takeIf { it.companyId == companyId(context) }

    suspend fun loadActiveOpportunity(context: Context, opportunityId: Long): OpportunityEntity? {
        val db = BizConnectDatabase.get(context.applicationContext)
        return db.opportunityDao().getById(opportunityId)
            ?.takeIf { it.companyId == companyId(context) && it.status == "ACTIVE" }
    }

    suspend fun saveDraftChanges(context: Context, edited: OpportunityEntity): Boolean =
        saveOpportunityChanges(context, edited, expectedStatus = "DRAFT")

    suspend fun saveActiveOpportunityChanges(context: Context, edited: OpportunityEntity): Boolean {
        if (edited.description.isBlank()) return false
        return saveOpportunityChanges(context, edited, expectedStatus = "ACTIVE")
    }

    private suspend fun saveOpportunityChanges(
        context: Context,
        edited: OpportunityEntity,
        expectedStatus: String
    ): Boolean {
        val editedTitle = edited.title.trim()
        if (editedTitle.isEmpty()) return false

        val db = BizConnectDatabase.get(context.applicationContext)

        // Checking and writing in one transaction prevents an edit from overwriting a concurrent publish.
        return db.withTransaction {
            val dao = db.opportunityDao()
            val current = dao.getById(edited.id)
                ?.takeIf { it.companyId == companyId(context) && it.status == expectedStatus }
                ?: return@withTransaction false

            dao.updateOpportunity(
                current.copy(
                    title = editedTitle,
                    category = edited.category,
                    description = edited.description.trim(),
                    requirements = edited.requirements?.trim(),
                    requiredSkills = edited.requiredSkills,
                    workMode = edited.workMode,
                    budgetMin = edited.budgetMin,
                    budgetMax = edited.budgetMax,
                    deadline = edited.deadline
                )
            ) == 1
        }
    }

    // Kept for screens that still call the existing method.
    fun updateApplicationStatus(context: Context, applicationId: Long, arStatus: String) {
        val appContext = context.applicationContext
        scope.launch {
            saveApplicationStatus(appContext, applicationId, arStatus)
        }
    }

    suspend fun loadApplication(
        context: Context,
        applicationId: Long,
        candidateId: Long
    ): ApplicationEntity? {
        val db = BizConnectDatabase.get(context.applicationContext)
        val application = db.applicationDao().getById(applicationId)
            ?.takeIf { it.providerId == candidateId }
            ?: return null

        val opportunity = db.opportunityDao().getById(application.opportunityId)
        return application.takeIf { opportunity?.companyId == companyId(context) }
    }

    suspend fun saveApplicationStatus(
        context: Context,
        applicationId: Long,
        arStatus: String
    ): Boolean {
        val dbStatus = when (arStatus) {
            "تمت الدعوة لمقابلة" -> "INTERVIEW"
            "مرفوض" -> "REJECTED"
            "تم القبول" -> "ACCEPTED"
            "قيد المراجعة" -> "UNDER_REVIEW"
            else -> return false
        }

        val db = BizConnectDatabase.get(context.applicationContext)
        return try {
            db.withTransaction {
                val applicationDao = db.applicationDao()
                val application = applicationDao.getById(applicationId)
                    ?: return@withTransaction false
                val opportunity = db.opportunityDao().getById(application.opportunityId)

                if (opportunity?.companyId != companyId(context)) {
                    return@withTransaction false
                }

                // Room's observer updates the displayed status after the write.
                applicationDao.updateStatus(applicationId, dbStatus) == 1
            }
        } catch (error: SQLiteException) {
            Log.e("CompanyDataStore", "Could not save application status", error)
            false
        }
    }

    fun updateProfile(context: Context, name: String, title: String, location: String, description: String) {
        val appContext = context.applicationContext
        val id = companyId(appContext)
        val db = BizConnectDatabase.get(appContext)

        scope.launch {
            try {
                db.companyDao().updateCompany(id, name, location, description)
                preferencesFor(appContext, id).edit().putString("companyTitle", title).apply()
                if (observedCompanyId == id && companyId(appContext) == id) {
                    Snapshot.withMutableSnapshot {
                        companyProfile = companyProfile.copy(
                            name = name, title = title, location = location, description = description
                        )
                        opportunities.indices.forEach { index ->
                            opportunities[index] = opportunities[index].copy(organization = name)
                        }
                    }
                }
            } catch (error: SQLiteException) {
                Log.e("CompanyDataStore", "Could not save company profile", error)
            }
        }
    }

    fun saveNotificationPreferences(
        context: Context,
        newApplicant: Boolean,
        interview: Boolean,
        marketing: Boolean,
        email: Boolean
    ) {
        val id = companyId(context)
        preferencesFor(context, id).edit()
            .putBoolean("newApplicantAlerts", newApplicant)
            .putBoolean("interviewReminders", interview)
            .putBoolean("marketingUpdates", marketing)
            .putBoolean("emailDigest", email)
            .apply()

        if (observedCompanyId == id) {
            newApplicantAlerts = newApplicant
            interviewReminders = interview
            marketingUpdates = marketing
            emailDigest = email
        }
    }

    private fun applicantRatingPreferences(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(
            "company_applicant_ratings",
            Context.MODE_PRIVATE
        )

    private fun applicantRatingKey(request: ApplicationEntity): String =
        "${request.opportunityId}:${request.id}:${request.providerId}"

    fun loadApplicantRating(
        context: Context,
        request: ApplicationEntity
    ): Pair<Int, String> {
        val preferences = applicantRatingPreferences(context)
        val key = applicantRatingKey(request)

        return preferences.getInt(key, 0).coerceIn(0, 5) to
            preferences.getString("${key}:note", "").orEmpty()
    }

    fun saveApplicantRating(
        context: Context,
        request: ApplicationEntity,
        rating: Int,
        note: String
    ) {
        if (rating !in 1..5 || note.length > 150) return

        val key = applicantRatingKey(request)

        applicantRatingPreferences(context)
            .edit()
            .putInt(key, rating)
            .putString("${key}:note", note)
            .apply()
    }
}
