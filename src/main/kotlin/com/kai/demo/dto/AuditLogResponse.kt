package com.kai.demo.dto

data class AuditLogResponse(
    val id: Long,
    val operatorEmail: String,
    val action: String,
    val targetType: String,
    val targetId: String,
    val oldValue: String?,
    val newValue: String?,
    val createdAt: String
)

