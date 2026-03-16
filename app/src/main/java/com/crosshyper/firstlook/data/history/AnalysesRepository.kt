package com.crosshyper.firstlook.data.history

import com.crosshyper.firstlook.domain.model.AnalysisMode
import com.crosshyper.firstlook.domain.model.SavedAnalysis

interface AnalysesRepository {
    suspend fun saveAnalysis(imageUri: String, mode: AnalysisMode, resultText: String): String
    suspend fun getUserHistory(modeFilter: AnalysisMode? = null): List<SavedAnalysis>
    suspend fun getAnalysisById(id: String): SavedAnalysis?
    suspend fun deleteAnalysis(id: String)
}

