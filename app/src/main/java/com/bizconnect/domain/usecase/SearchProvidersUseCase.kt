// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.domain.usecase

import com.bizconnect.domain.model.ProviderFilter
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.domain.repository.ServiceProviderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Step 3 of the M2 walk-through: clean the query, check the filter, sort by rating. */
class SearchProvidersUseCase(private val repository: ServiceProviderRepository) {
    operator fun invoke(query: String, filter: ProviderFilter): Flow<List<ServiceProvider>> {
        val safeFilter = if (filter.minPrice > filter.maxPrice) filter.copy(minPrice = 0) else filter
        return repository.searchProviders(query.trim(), safeFilter)
            .map { list -> list.sortedByDescending { it.rating } }
    }
}
