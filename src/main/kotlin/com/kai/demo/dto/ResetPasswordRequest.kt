package com.kai.demo.dto

import jakarta.validation.constraints.NotBlank

data class ResetPasswordRequest(
    @field:NotBlank
    val email: String,
    @field:NotBlank
    val newPassword: String
)

