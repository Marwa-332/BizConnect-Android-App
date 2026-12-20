// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.domain.usecase

import kotlin.math.roundToInt

/**
 * Match % between a service provider and an opportunity (shown on opportunity cards and Match Result).
 * 60% skills (required skills the provider has), 25% location / work mode, 15% category.
 */
object MatchCalculator {

    fun percent(
        requiredSkills: List<String>,
        providerSkills: List<String>,
        workMode: String,
        opportunityCity: String?,
        providerCity: String?,
        opportunityCategory: String,
        providerCategories: Set<String>
    ): Int {
        val skills = if (requiredSkills.isEmpty()) 1.0
        else requiredSkills.count { it in providerSkills }.toDouble() / requiredSkills.size
        val location = when {
            workMode == "REMOTE" -> 1.0
            opportunityCity != null && providerCity != null && providerCity.contains(opportunityCity) -> 1.0
            workMode == "HYBRID" -> 0.7
            else -> 0.4
        }
        val category = if (opportunityCategory in providerCategories) 1.0 else 0.4
        return ((skills * 0.60 + location * 0.25 + category * 0.15) * 100).roundToInt().coerceIn(0, 100)
    }
}
