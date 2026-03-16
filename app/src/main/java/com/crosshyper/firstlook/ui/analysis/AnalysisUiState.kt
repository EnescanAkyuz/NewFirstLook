package com.crosshyper.firstlook.ui.analysis

import android.net.Uri
import com.crosshyper.firstlook.domain.model.AnalysisMode

sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState

    data class Picking(
        val mode: AnalysisMode
    ) : AnalysisUiState

    data class Loading(
        val progress: Float,
        val secondsRemaining: Int
    ) : AnalysisUiState

    data class Success(
        val analysisId: String
    ) : AnalysisUiState

    data class Error(
        val message: String
    ) : AnalysisUiState
}

