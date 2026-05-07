package com.kai.demo.repository

import com.kai.demo.entity.AuditLogEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AuditLogRepository : JpaRepository<AuditLogEntity, Long> {
    fun findAllByOrderByCreatedAtDesc(): List<AuditLogEntity>
}

