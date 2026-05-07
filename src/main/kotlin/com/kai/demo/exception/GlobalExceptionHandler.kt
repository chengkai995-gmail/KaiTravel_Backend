package com.kai.demo.exception

import com.kai.demo.dto.ApiResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ApiResponse<Nothing>> {
        val errors = ex.bindingResult.fieldErrors.associate {
            it.field to (it.defaultMessage ?: "invalid")
        }
        val body = ApiResponse.error<Nothing>(
            message = "Input validation failed: $errors",
            errorCode = "VALIDATION_ERROR"
        )
        return ResponseEntity.badRequest().body(body)
    }

    @ExceptionHandler(BusinessException::class)
    fun handleBusiness(ex: BusinessException): ResponseEntity<ApiResponse<Nothing>> {
        val body = ApiResponse.error<Nothing>(
            message = ex.message,
            errorCode = ex.code
        )

        return ResponseEntity.badRequest().body(body)
    }
}