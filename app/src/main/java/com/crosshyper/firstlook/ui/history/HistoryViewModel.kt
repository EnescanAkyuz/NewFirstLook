package com.crosshyper.firstlook.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crosshyper.firstlook.data.history.AnalysesRepository
import com.crosshyper.firstlook.domain.model.AnalysisMode
import com.crosshyper.firstlook.domain.model.SavedAnalysis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HistoryUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val items: List<SavedAnalysis> = emptyList(),
    val selectedTab: HistoryTab = HistoryTab.All
)

enum class HistoryTab { All, Professional, Social, Partner }

class HistoryViewModel(
    private val repository: AnalysesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState(isLoading = true))
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun onTabSelected(tab: HistoryTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val filter = when (_uiState.value.selectedTab) {
                    HistoryTab.All -> null
                    HistoryTab.Professional -> AnalysisMode.PROFESSIONAL
                    HistoryTab.Social -> AnalysisMode.SOCIAL
                    HistoryTab.Partner -> AnalysisMode.PARTNER
                }
                val items = repository.getUserHistory(filter)
                _uiState.value = _uiState.value.copy(isLoading = false, items = items)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message ?: "Hata")
            }
        }
    }
}

