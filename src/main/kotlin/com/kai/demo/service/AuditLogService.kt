package com.kai.demo.service

import com.kai.demo.entity.AuditLogEntity
import com.kai.demo.repository.AuditLogRepository
import org.springframework.stereotype.Service

@Service
class AuditLogService(
    private val auditLogRepository: AuditLogRepository
) {

    fun log(
        operatorEmail: String,
        action: String,
        targetType: String,
        targetId: String,
        oldValue: String? = null,
        newValue: String? = null
    ) {
        auditLogRepository.save(
            AuditLogEntity(
                operatorEmail = operatorEmail,
                action = action,
                targetType = targetType,
                targetId = targetId,
                oldValue = oldValue,
                newValue = newValue
            )
        )
    }

    fun findAll(): List<AuditLogEntity> =
        auditLogRepository.findAllByOrderByCreatedAtDesc()
}

