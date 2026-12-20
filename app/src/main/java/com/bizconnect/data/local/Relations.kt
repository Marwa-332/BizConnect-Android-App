// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.local

import androidx.room.Embedded

// Query results that join two or more tables. Room fills @Embedded from the entity's columns
// and the other fields from the column aliases used in the @Query (AS name, AS category, ...).

/** service_provider + the user's name + the category of the provider's first skill. */
data class ProviderWithUser(
    @Embedded val provider: ServiceProviderEntity,
    val name: String,
    val category: String?
)

/** opportunity + the name of the company that posted it. */
data class OpportunityWithCompany(
    @Embedded val opportunity: OpportunityEntity,
    val companyName: String
)

/** review + the reviewer's name. */
data class ReviewWithAuthor(
    @Embedded val review: ReviewEntity,
    val authorName: String
)

/** project_request (an order) + provider name + package title + whether it was already reviewed. */
data class OrderRow(
    @Embedded val request: ProjectRequestEntity,
    val providerName: String,
    val packageTitle: String,
    val reviewed: Boolean
)
