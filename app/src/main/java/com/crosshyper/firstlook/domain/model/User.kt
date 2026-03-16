package com.crosshyper.firstlook.domain.model

data class User(
    val name: String,
    val email: String,
    val profileImageUrl: String,
    val credits: Int,
    val balance: Double,
    val isPro: Boolean = false
)
