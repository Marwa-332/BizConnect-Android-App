// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.bizconnect.R
import com.bizconnect.domain.model.ApplicationStatus
import com.bizconnect.domain.model.RequestStatus
import com.bizconnect.domain.model.WorkMode

// Translated names for values that come from the data layer.
// Use these in screens instead of `.label` (which is always Arabic):
//     StatusBadge(application.status.displayName(), application.status.color())

@Composable
fun ApplicationStatus.displayName(): String = stringResource(
    when (this) {
        ApplicationStatus.UNDER_REVIEW -> R.string.status_under_review
        ApplicationStatus.INTERVIEW -> R.string.status_interview
        ApplicationStatus.ACCEPTED -> R.string.status_accepted
        ApplicationStatus.REJECTED -> R.string.status_rejected
    }
)

@Composable
fun RequestStatus.displayName(): String = stringResource(
    when (this) {
        RequestStatus.RECEIVED -> R.string.order_received
        RequestStatus.IN_PROGRESS -> R.string.order_in_progress
        RequestStatus.DELIVERED -> R.string.order_delivered
        RequestStatus.COMPLETED -> R.string.order_completed
        RequestStatus.CANCELLED -> R.string.order_cancelled
    }
)

@Composable
fun WorkMode.displayName(): String = stringResource(
    when (this) {
        WorkMode.REMOTE -> R.string.work_mode_remote
        WorkMode.ONSITE -> R.string.work_mode_onsite
        WorkMode.HYBRID -> R.string.work_mode_hybrid
    }
)

private val categoryNames: Map<String, Int> = mapOf(
    "الكل" to R.string.category_all,
    "التصميم" to R.string.category_design,
    "التقنية" to R.string.category_tech,
    "التسويق" to R.string.category_marketing,
    "التصوير" to R.string.category_photography,
    "الأعمال" to R.string.category_business
)

private val skillNames: Map<String, Int> = mapOf(
    "التصميم الجرافيكي" to R.string.skill_graphic_design,
    "تصميم UI/UX" to R.string.skill_ui_ux,
    "التصوير" to R.string.skill_photography,
    "التسويق الرقمي" to R.string.skill_digital_marketing,
    "كتابة المحتوى" to R.string.skill_content_writing,
    "تطوير الويب" to R.string.skill_web_development,
    "إدارة المشاريع" to R.string.skill_project_management,
    "تحليل البيانات" to R.string.skill_data_analysis,
    "المحاسبة" to R.string.skill_accounting,
    "خدمة العملاء" to R.string.skill_customer_service
)

private val cityNames: Map<String, Int> = mapOf(
    "الدمام" to R.string.city_dammam,
    "الرياض" to R.string.city_riyadh,
    "جدة" to R.string.city_jeddah,
    "الخبر" to R.string.city_khobar
)

@Composable
private fun translated(value: String, names: Map<String, Int>): String {
    @StringRes val id = names[value] ?: return value
    return stringResource(id)
}

/** "التصميم" → "Design" in English. Unknown values are shown as they are. Keep the Arabic value for filtering. */
@Composable
fun categoryLabel(category: String): String = translated(category, categoryNames)

/** "تصميم UI/UX" → "UI/UX design" in English. */
@Composable
fun skillLabel(skill: String): String = translated(skill, skillNames)

/** "الدمام" → "Dammam" in English. */
@Composable
fun cityLabel(city: String): String = translated(city, cityNames)
