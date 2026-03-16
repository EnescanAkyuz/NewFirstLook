package com.crosshyper.firstlook.domain.model

data class AnalysisResult(
    val trustworthiness: Int,
    val approachability: Int,
    val confidence: Int,
    val recommendations: List<String>,
    val imageUrl: String,
    val lightingQuality: String,
    val facialClarity: String
)
