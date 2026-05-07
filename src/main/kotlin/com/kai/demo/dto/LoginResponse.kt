package com.kai.demo.dto

data class LoginResponse(
    val token: String,
    val refreshToken: String
)

