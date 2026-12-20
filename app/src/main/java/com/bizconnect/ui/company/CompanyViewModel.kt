package com.bizconnect.ui.company

import android.app.Application
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bizconnect.R
import com.bizconnect.data.local.OpportunityEntity
import com.bizconnect.data.repository.CompanyApplicationItem
import com.bizconnect.data.repository.CompanyDataStore
import com.bizconnect.data.repository.CompanyOpportunityItem
import com.bizconnect.data.repository.CompanyProfileData
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.stateIn

enum class OpportunityAction { CLOSE, PAUSE, RESUME, PUBLISH_DRAFT, DELETE_DRAFT }

data class OpportunityActionState(
    val action: OpportunityAction? = null,
    val opportunityId: Long? = null,
    val isSaving: Boolean = false,
    val errorMessage: Int? = null
)

data class ApplicationStatusSaveState(
    val isSaving: Boolean = false,
    val saved: Boolean? = null,
    val successMessage: String? = null
)

data class CompanyUiState(
    val profile: CompanyProfileData = CompanyProfileData(),
    val opportunities: List<CompanyOpportunityItem> = emptyList(),
    val applications: List<CompanyApplicationItem> = emptyList(),
    val newApplicantAlerts: Boolean = true,
    val interviewReminders: Boolean = true,
    val marketingUpdates: Boolean = false,
    val emailDigest: Boolean = true
)

data class OpportunityFormSaveState(
    val isSaving: Boolean = false,
    val asDraft: Boolean = false,
    val saved: Boolean? = null,
    val failedWithException: Boolean = false
)

class CompanyViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext

    init {
        CompanyDataStore.initialize(appContext)
    }

    val uiState: StateFlow<CompanyUiState> = snapshotFlow {
        CompanyUiState(
            profile = CompanyDataStore.companyProfile,
            opportunities = CompanyDataStore.opportunities.toList(),
            applications = CompanyDataStore.applications.toList(),
            newApplicantAlerts = CompanyDataStore.newApplicantAlerts,
            interviewReminders = CompanyDataStore.interviewReminders,
            marketingUpdates = CompanyDataStore.marketingUpdates,
            emailDigest = CompanyDataStore.emailDigest
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CompanyUiState()
    )

    private val _opportunityFormSave = MutableStateFlow(OpportunityFormSaveState())
    val opportunityFormSave = _opportunityFormSave.asStateFlow()

    fun saveOpportunityForm(
        edited: OpportunityEntity?,
        isEditingActive: Boolean,
        title: String,
        category: String,
        workMode: String,
        budget: String,
        deadline: String,
        description: String,
        requirements: String,
        asDraft: Boolean
    ) {
        if (_opportunityFormSave.value != OpportunityFormSaveState()) return
        val pending = OpportunityFormSaveState(isSaving = true, asDraft = asDraft)
        _opportunityFormSave.value = pending

        viewModelScope.launch {
            val result = try {
                val saved = when {
                    edited == null -> addOpportunity(
                        title, category, workMode, budget, deadline, description, requirements, asDraft
                    )
                    isEditingActive -> saveActiveOpportunityChanges(edited)
                    else -> saveDraftChanges(edited)
                }
                pending.copy(isSaving = false, saved = saved)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                pending.copy(isSaving = false, saved = false, failedWithException = true)
            }
            _opportunityFormSave.value = result
        }
    }

    fun consumeOpportunityFormSave(result: OpportunityFormSaveState) {
        _opportunityFormSave.compareAndSet(result, OpportunityFormSaveState())
    }

    suspend fun addOpportunity(
        title: String,
        category: String,
        workMode: String,
        budget: String,
        deadline: String,
        description: String,
        requirements: String,
        asDraft: Boolean = false
    ): Boolean = CompanyDataStore.addOpportunity(
        context = appContext,
        title = title,
        category = category,
        workMode = workMode,
        budget = budget,
        deadline = deadline,
        description = description,
        requirements = requirements,
        asDraft = asDraft
    )

    private val _opportunityAction = MutableStateFlow(OpportunityActionState())
    val opportunityAction = _opportunityAction.asStateFlow()

    fun changeOpportunity(id: Long, action: OpportunityAction) {
        if (_opportunityAction.value.action != null) return

        val pending = OpportunityActionState(action, id, isSaving = true)
        _opportunityAction.value = pending

        viewModelScope.launch {
            val errorMessage = try {
                when (action) {
                    OpportunityAction.CLOSE ->
                        if (CompanyDataStore.closeOpportunity(appContext, id)) null
                        else R.string.company_opportunities_couldn_close_please_check
                    OpportunityAction.PAUSE ->
                        if (CompanyDataStore.pauseOpportunity(appContext, id)) null
                        else R.string.company_opportunities_status_change_failed
                    OpportunityAction.RESUME ->
                        if (CompanyDataStore.resumeOpportunity(appContext, id)) null
                        else R.string.company_opportunities_status_change_failed
                    OpportunityAction.PUBLISH_DRAFT -> publishDraftError(id)
                    OpportunityAction.DELETE_DRAFT ->
                        if (CompanyDataStore.deleteDraft(appContext, id)) null
                        else R.string.company_opportunities_couldn_delete_draft
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                when (action) {
                    OpportunityAction.PAUSE, OpportunityAction.RESUME ->
                        R.string.company_opportunities_status_change_failed
                    OpportunityAction.DELETE_DRAFT ->
                        R.string.company_opportunities_couldn_delete_draft_please
                    else -> R.string.company_opportunities_couldn_save_change_please
                }
            }
            _opportunityAction.value = pending.copy(isSaving = false, errorMessage = errorMessage)
        }
    }

    fun consumeOpportunityAction(result: OpportunityActionState) {
        _opportunityAction.compareAndSet(result, OpportunityActionState())
    }

    private suspend fun publishDraftError(id: Long): Int? {
        if (CompanyDataStore.publishDraft(appContext, id)) return null

        val draft = loadDraft(id)
            ?: return R.string.company_opportunities_couldn_publish_draft_may
        if (draft.title.isBlank() || draft.description.isBlank()) {
            return R.string.company_opportunities_enter_opportunity_title_description
        }

        val zone = java.time.ZoneId.systemDefault()
        val deadline = draft.deadline.takeIf { it != 0L }?.let {
            java.time.Instant.ofEpochMilli(it).atZone(zone).toLocalDate()
        }
        return if (deadline?.isBefore(java.time.LocalDate.now(zone)) == true) {
            R.string.company_opportunities_application_deadline_has_passed
        } else {
            R.string.company_opportunities_couldn_publish_draft_please
        }
    }

    suspend fun loadDraft(opportunityId: Long): OpportunityEntity? =
        CompanyDataStore.loadDraft(appContext, opportunityId)

    suspend fun saveDraftChanges(edited: OpportunityEntity): Boolean =
        CompanyDataStore.saveDraftChanges(appContext, edited)

    suspend fun loadCompanyOpportunityDetails(opportunityId: Long): OpportunityEntity? =
        CompanyDataStore.loadCompanyOpportunityDetails(appContext, opportunityId)

    suspend fun loadActiveOpportunity(opportunityId: Long): OpportunityEntity? =
        CompanyDataStore.loadActiveOpportunity(appContext, opportunityId)

    suspend fun saveActiveOpportunityChanges(edited: OpportunityEntity): Boolean =
        CompanyDataStore.saveActiveOpportunityChanges(appContext, edited)

    suspend fun loadApplication(applicationId: Long, candidateId: Long) =
        CompanyDataStore.loadApplication(appContext, applicationId, candidateId)

    private val _applicationStatusSave = MutableStateFlow(ApplicationStatusSaveState())
    val applicationStatusSave = _applicationStatusSave.asStateFlow()

    fun saveApplicationStatus(applicationId: Long, arStatus: String, successMessage: String) {
        if (_applicationStatusSave.value != ApplicationStatusSaveState()) return
        _applicationStatusSave.value = ApplicationStatusSaveState(isSaving = true)

        viewModelScope.launch {
            val saved = try {
                CompanyDataStore.saveApplicationStatus(appContext, applicationId, arStatus)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                false
            }
            _applicationStatusSave.value = ApplicationStatusSaveState(
                saved = saved,
                successMessage = successMessage
            )
        }
    }

    fun consumeApplicationStatusSave(result: ApplicationStatusSaveState) {
        _applicationStatusSave.compareAndSet(result, ApplicationStatusSaveState())
    }

    fun updateProfile(name: String, title: String, location: String, description: String) {
        CompanyDataStore.updateProfile(appContext, name, title, location, description)
    }

    fun saveNotificationPreferences(
        newApplicant: Boolean,
        interview: Boolean,
        marketing: Boolean,
        email: Boolean
    ) {
        CompanyDataStore.saveNotificationPreferences(
            context = appContext,
            newApplicant = newApplicant,
            interview = interview,
            marketing = marketing,
            email = email
        )
    }

    inner class ApplicantRatingState(
        private val request: com.bizconnect.data.local.ApplicationEntity
    ) {
        private val initial = CompanyDataStore.loadApplicantRating(
            appContext,
            request
        )

        private val _rating =
            androidx.compose.runtime.mutableIntStateOf(initial.first)

        private val _note =
            androidx.compose.runtime.mutableStateOf(initial.second)

        val rating: Int get() = _rating.intValue
        val note: String get() = _note.value

        fun onRate(stars: Int) {
            if (stars !in 1..5) return

            CompanyDataStore.saveApplicantRating(
                appContext, request, stars, note
            )
            _rating.intValue = stars
        }

        fun onNoteChange(value: String) {
            if (value.length > 150 || rating == 0) return

            CompanyDataStore.saveApplicantRating(
                appContext, request, rating, value
            )
            _note.value = value
        }
    }

    fun applicantRating(
        request: com.bizconnect.data.local.ApplicationEntity
    ): ApplicantRatingState = ApplicantRatingState(request)
}