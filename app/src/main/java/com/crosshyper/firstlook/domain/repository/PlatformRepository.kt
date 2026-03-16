package com.crosshyper.firstlook.domain.repository

import com.crosshyper.firstlook.domain.model.Platform

interface PlatformRepository {
    fun getOnboardingPlatforms(): List<Platform>
}
