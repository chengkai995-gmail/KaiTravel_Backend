package com.kai.demo.dto

data class UserResponse(
    val roleType: String,
    val status: String,
    val name: String,
    val email: String,
    val emailVerified: Boolean,
    val phone: String,
    val birthday: String?,
    val gender: String?,
    val address: String,
    val city: String,
    val postCode: String,
    val marketingConsent: Boolean,
    val lastLoginAt: String?,
    val createdAt: String
)
