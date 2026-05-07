package com.kai.demo.dto

import jakarta.validation.constraints.NotBlank

data class CreateUserRequest(

    @field:NotBlank
    val name: String,
    @field:NotBlank
    val email: String,
    @field:NotBlank
    val password: String,
    val phone: String = "",
    val birthday: String? = null,
    val gender: String? = null,
    val address: String = "",
    val city: String = "",
    val postCode: String = "",
    val marketingConsent: Boolean = false
)
