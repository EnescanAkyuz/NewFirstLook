package com.crosshyper.firstlook.ui.onboarding

import androidx.lifecycle.ViewModel
import com.crosshyper.firstlook.domain.model.Platform
import com.crosshyper.firstlook.domain.usecase.GetPlatformsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OnboardingViewModel(
    private val getPlatformsUseCase: GetPlatformsUseCase
) : ViewModel() {

    private val _platforms = MutableStateFlow<List<Platform>>(emptyList())
    val platforms: StateFlow<List<Platform>> = _platforms.asStateFlow()

    init {
        loadPlatforms()
    }

    private fun loadPlatforms() {
        _platforms.value = getPlatformsUseCase()
    }
}
