package com.crosshyper.firstlook.domain.model

data class Platform(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String,
    val iconName: String, // Material symbol equivalent
    val iconColor: Long // Hex color
)
