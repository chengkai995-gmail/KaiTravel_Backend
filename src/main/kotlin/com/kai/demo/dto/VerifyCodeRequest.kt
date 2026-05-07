package com.kai.demo.dto

import jakarta.validation.constraints.NotBlank

data class VerifyCodeRequest(
    @field:NotBlank
    val email: String,
    @field:NotBlank
    val code: String
)

