package com.crosshyper.firstlook.domain.model

import java.util.Date

data class SavedAnalysis(
    val id: String,
    val userId: String,
    val imageUri: String,
    val mode: AnalysisMode,
    val resultText: String,
    val createdAt: Date?
)

