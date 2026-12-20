package com.bizconnect.ui.company

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.bizconnect.R

@Composable
internal fun companyOpportunityCreatedText(createdAt: Long): String {
    val minutes = ((System.currentTimeMillis() - createdAt) / 60_000L).coerceAtLeast(0L)
    return when {
        minutes < 1 -> stringResource(R.string.company_created_now)
        minutes < 60 -> {
            val count = minutes.toInt()
            pluralStringResource(R.plurals.company_created_minutes_ago, count, count)
        }
        minutes < 1_440 -> {
            val count = (minutes / 60).toInt()
            pluralStringResource(R.plurals.company_created_hours_ago, count, count)
        }
        else -> {
            val count = (minutes / 1_440).toInt()
            pluralStringResource(R.plurals.company_created_days_ago, count, count)
        }
    }
}