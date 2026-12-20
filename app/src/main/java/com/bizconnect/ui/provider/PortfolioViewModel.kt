// Screen 20 — Portfolio · Owner: Lena Aldossary
package com.bizconnect.ui.provider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.PortfolioWork
import com.bizconnect.domain.repository.ProviderProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PortfolioEditorState(
    val showDialog: Boolean = false,
    val workTitle: String = "",
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false
)

class PortfolioViewModel(
    private val repository: ProviderProfileRepository
) : ViewModel() {

    val uiState: StateFlow<List<PortfolioWork>> =
        repository.observeMyPortfolio()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )

    private val _editorState =
        MutableStateFlow(PortfolioEditorState())

    val editorState = _editorState.asStateFlow()

    fun openAddDialog() {
        _editorState.value =
            PortfolioEditorState(showDialog = true)
    }

    fun updateWorkTitle(title: String) {
        _editorState.value = _editorState.value.copy(
            workTitle = title,
            saveFailed = false
        )
    }

    fun dismissAddDialog() {
        if (!_editorState.value.isSaving) {
            _editorState.value = PortfolioEditorState()
        }
    }

    fun addWork() {
        val state = _editorState.value
        val title = state.workTitle.trim()

        if (title.isBlank() || state.isSaving) return

        _editorState.value = state.copy(
            isSaving = true,
            saveFailed = false
        )

        viewModelScope.launch {
            try {
                repository.addPortfolioWork(
                    title = title,
                    imageKey = "design"
                )

                _editorState.value = PortfolioEditorState()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _editorState.value = _editorState.value.copy(
                    isSaving = false,
                    saveFailed = true
                )
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                PortfolioViewModel(
                    bizConnectContainer()
                        .providerProfileRepository
                )
            }
        }
    }
}