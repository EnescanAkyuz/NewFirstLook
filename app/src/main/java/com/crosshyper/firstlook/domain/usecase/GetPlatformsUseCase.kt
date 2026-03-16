package com.crosshyper.firstlook.domain.usecase

import com.crosshyper.firstlook.domain.model.Platform
import com.crosshyper.firstlook.domain.repository.PlatformRepository

class GetPlatformsUseCase(private val repository: PlatformRepository) {
    operator fun invoke(): List<Platform> {
        return repository.getOnboardingPlatforms()
    }
}
