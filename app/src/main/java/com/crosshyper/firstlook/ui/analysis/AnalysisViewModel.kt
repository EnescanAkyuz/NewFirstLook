package com.crosshyper.firstlook.ui.analysis

import android.content.ContentResolver
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crosshyper.firstlook.data.ai.GeminiClient
import com.crosshyper.firstlook.data.ai.ImageBase64Encoder
import com.crosshyper.firstlook.data.history.AnalysesRepository
import com.crosshyper.firstlook.domain.model.AnalysisMode
import com.crosshyper.firstlook.domain.model.AnalysisResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AnalysisViewModel(
    private val geminiClient: GeminiClient,
    private val analysesRepository: AnalysesRepository
) : ViewModel() {

    var uiState by mutableStateOf<AnalysisUiState>(AnalysisUiState.Idle)
        private set

    var selectedMode by mutableStateOf(AnalysisMode.PARTNER)
        private set

    var selectedImageUri by mutableStateOf<Uri?>(null)
        private set

    // Eski UI parçaları için fallback demo result (Results ekranı artık Firestore metni de gösterecek)
    var result by mutableStateOf(
        AnalysisResult(
            trustworthiness = 92,
            approachability = 78,
            confidence = 85,
            recommendations = listOf(
                "Başınızı hafif sola eğmek yaklaşılabilirliği artırabilir.",
                "Göz teması güçlü; alt göz kapağı kasılmasını (squinch) deneyebilirsiniz.",
                "Arka plan nötr; hafif bulanık ofis ortamı profesyonel etkiyi güçlendirebilir."
            ),
            imageUrl = "",
            lightingQuality = "-",
            facialClarity = "-"
        )
    )

    var progress by mutableFloatStateOf(0.0f)
        private set

    var secondsRemaining by mutableIntStateOf(0)
        private set

    var isFinished by mutableStateOf(false)
        private set

    private var analysisJob: Job? = null

    fun setMode(mode: AnalysisMode) {
        selectedMode = mode
    }

    fun setSelectedImage(uri: Uri?) {
        selectedImageUri = uri
        // Loading ekranında resmi göstermek için
        if (uri != null) {
            result = result.copy(imageUrl = uri.toString())
        }
    }

    fun startAnalysis(contentResolver: ContentResolver) {
        val uri = selectedImageUri
        if (uri == null) {
            uiState = AnalysisUiState.Error("Lütfen bir fotoğraf seçin.")
            return
        }

        if (analysisJob != null) return

        uiState = AnalysisUiState.Loading(progress = 0.02f, secondsRemaining = 10)
        isFinished = false

        analysisJob = viewModelScope.launch {
            try {
                // Basit progress simülasyonu
                launch { runProgressSimulation(totalSeconds = 10, start = 0.02f) }

                val base64 = ImageBase64Encoder.encodeToBase64(contentResolver, uri)
                val text = geminiClient.analyzeImageBase64Jpeg(base64, selectedMode)

                val analysisId = analysesRepository.saveAnalysis(
                    imageUri = uri.toString(),
                    mode = selectedMode,
                    resultText = text
                )

                uiState = AnalysisUiState.Success(analysisId)
                isFinished = true
            } catch (e: Exception) {
                uiState = AnalysisUiState.Error(e.message ?: "Beklenmeyen hata")
                isFinished = false
            } finally {
                analysisJob = null
            }
        }
    }

    private suspend fun runProgressSimulation(totalSeconds: Int, start: Float) {
        progress = start
        secondsRemaining = totalSeconds
        val steps = totalSeconds * 10
        repeat(steps) { i ->
            delay(100)
            val t = (i + 1) / steps.toFloat()
            progress = (start + (0.95f - start) * t).coerceIn(0f, 1f)
            val remaining = (totalSeconds - ((i + 1) / 10)).coerceAtLeast(0)
            secondsRemaining = remaining
        }
    }

    fun reset() {
        analysisJob?.cancel()
        analysisJob = null
        progress = 0f
        secondsRemaining = 0
        isFinished = false
        uiState = AnalysisUiState.Idle
    }

    suspend fun loadSavedAnalysisText(analysisId: String): String {
        val saved = analysesRepository.getAnalysisById(analysisId)
        if (saved?.imageUri?.isNotBlank() == true) {
            setSelectedImage(Uri.parse(saved.imageUri))
        }
        return saved?.resultText.orEmpty()
    }
}
