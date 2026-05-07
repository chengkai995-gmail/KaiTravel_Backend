package com.kai.demo.dto

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val errorCode: String? = null,
    val data: T? = null
) {
    companion object {
        fun <T> success(message: String, data: T? = null): ApiResponse<T> =
            ApiResponse(success = true, message = message, data = data)

        fun <T> error(message: String, errorCode: String): ApiResponse<T> =
            ApiResponse(success = false, message = message, errorCode = errorCode)
    }
}

