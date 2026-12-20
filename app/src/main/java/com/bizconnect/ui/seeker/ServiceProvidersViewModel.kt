// Screen 23 — Service Providers (ViewModel)
// Owner: Lena Aldossary
package com.bizconnect.ui.seeker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bizconnect.domain.model.ProviderFilter
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.domain.repository.ServiceProviderRepository
import com.bizconnect.domain.usecase.SearchProvidersUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ServiceProvidersUiState(
    val query: String = "",
    val selectedCategory: String = "الكل",
    val filter: ProviderFilter = ProviderFilter(),
    val providers: List<ServiceProvider> = emptyList(),
    val savedIds: Set<Long> = emptySet(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val savedError: Boolean = false
)

sealed interface ServiceProvidersEvent {

    data class QueryChanged(
        val query: String
    ) : ServiceProvidersEvent

    data class CategorySelected(
        val category: String
    ) : ServiceProvidersEvent

    data class FiltersApplied(
        val filter: ProviderFilter
    ) : ServiceProvidersEvent

    data class ProviderClicked(
        val providerId: Long
    ) : ServiceProvidersEvent

    data class ToggleSaved(
        val providerId: Long
    ) : ServiceProvidersEvent

    data object Retry : ServiceProvidersEvent
}

class ServiceProvidersViewModel(
    private val searchProviders: SearchProvidersUseCase,
    private val repository: ServiceProviderRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(ServiceProvidersUiState())

    val uiState: StateFlow<ServiceProvidersUiState> =
        _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        observeSavedProviders()
        search()
    }

    private fun observeSavedProviders() {
        viewModelScope.launch {
            repository.observeSavedIds()
                .catch {
                    _uiState.update {
                        it.copy(savedError = true)
                    }
                }
                .collect { ids ->
                    _uiState.update {
                        it.copy(
                            savedIds = ids,
                            savedError = false
                        )
                    }
                }
        }
    }

    fun onEvent(event: ServiceProvidersEvent) {

        when (event) {

            is ServiceProvidersEvent.QueryChanged -> {
                _uiState.update {
                    it.copy(query = event.query)
                }
                search()
            }

            is ServiceProvidersEvent.CategorySelected -> {
                _uiState.update {
                    it.copy(
                        selectedCategory = event.category
                    )
                }
                search()
            }

            is ServiceProvidersEvent.FiltersApplied -> {
                _uiState.update {
                    it.copy(filter = event.filter)
                }
                search()
            }

            is ServiceProvidersEvent.ToggleSaved -> {
                toggleSaved(event.providerId)
            }

            is ServiceProvidersEvent.ProviderClicked -> Unit

            ServiceProvidersEvent.Retry -> search()
        }
    }

    private fun toggleSaved(providerId: Long) {
        viewModelScope.launch {
            try {
                repository.toggleSaved(providerId)

                _uiState.update {
                    it.copy(savedError = false)
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(savedError = true)
                }
            }
        }
    }

    private fun search() {

        val state = _uiState.value

        val category = state.selectedCategory
            .takeIf { it != "الكل" }

        searchJob?.cancel()

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        searchJob = viewModelScope.launch {

            searchProviders(
                state.query,
                state.filter.copy(category = category)
            )
                .catch {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "search_failed"
                        )
                    }
                }
                .collect { list ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            providers = list,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    companion object {

        fun factory(
            useCase: SearchProvidersUseCase,
            repository: ServiceProviderRepository
        ) = object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T = ServiceProvidersViewModel(
                useCase,
                repository
            ) as T
        }
    }
}
