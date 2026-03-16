package com.crosshyper.firstlook.data.repository

import com.crosshyper.firstlook.domain.model.Platform
import com.crosshyper.firstlook.domain.repository.PlatformRepository

class PlatformRepositoryImpl : PlatformRepository {
    override fun getOnboardingPlatforms(): List<Platform> {
        return listOf(
            Platform(
                id = "linkedin",
                name = "LinkedIn",
                description = "Professional Profile",
                imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAfjiYOURitNvXX50hTONhLKJ_Blocbb6-8wjhvzdJwBopm-MxK4DXW5ernpCt9IROviqYiap2ahXJTwjah4CYL3uBnehq2u3Y7ce9Le6SVu82GBQugvdVLLzYYrJDb9sxzZP9yHR0yV7YcOnJJQljSTKp8Wg2NRzndE5Tln6fmoSDLtvPaIido9gzQfmaHZhq-IkLnKb8fx2Ol_c2bqPbtdwOLH60hPu_-lF63f2o7WqqtADFYGF2qXNJTgIEWfmgeyJ0B4r4qUxRP",
                iconName = "verified",
                iconColor = 0xFF0077B5
            ),
            Platform(
                id = "tinder",
                name = "Tinder",
                description = "Dating & Connection",
                imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBAHIMKqxSYkn_X1VQjFu2mYASfBHr8uGYYFijCPhEKd18LAonwwqxHWqCXZorlhJPTsDn8gT5NBJGjOZCBG7parFL2LI2HBX7wBenBDWh59INyNGCKh034G1FkXpoo9nT-7AcEJ7-EptZ0M0ame_o3OWvaj4wosCs4j4WmlcAzunkGHwYVyDOZaM2bXs1R0_utNgCUO_PCJM20GQqMbwV9yiTzdwIVecmsWKmRUsp0VUzjrctgOxhoUOEnSXfHGdN4ZMjV2XM19yEK",
                iconName = "favorite",
                iconColor = 0xFFFE3C72
            ),
            Platform(
                id = "instagram",
                name = "Instagram",
                description = "Social & Lifestyle",
                imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDuHzSw2yLad_rj4mFnAqtTwcuioD63G1T-YCccaB6OImyH0yGNwxGBfVLw0VAacelESt7rcHSpKnOYVs4s1JZaXlREMsC_0xTwVNImTk0HsBVBmcfG3ceZNa9Jne0_JIx_-yFfe71zoeJUPMNaF_hxnVidrgYiiD9fuKYJhfHdnX6AGJzivsPo3ZY5UXxDzQw9l8jQP93VMvU1yEIWqgz8SOvNCR8C-Za_JdbRMsrqr2FyL50-41wnvzIWGw-ON-4l_ncLMr41moYA",
                iconName = "photo_camera",
                iconColor = 0xFFE4405F
            )
        )
    }
}
