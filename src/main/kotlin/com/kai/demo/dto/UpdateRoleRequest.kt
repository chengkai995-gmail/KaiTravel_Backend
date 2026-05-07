package com.kai.demo.dto

import jakarta.validation.constraints.NotBlank

data class UpdateRoleRequest(
    @field:NotBlank
    val email: String,
    @field:NotBlank
    val roleType: String
)

