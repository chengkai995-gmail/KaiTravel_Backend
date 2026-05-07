package com.kai.demo.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "audit_logs")
class AuditLogEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val operatorEmail: String,

    @Column(nullable = false)
    val action: String,

    @Column(nullable = false)
    val targetType: String,

    @Column(nullable = false)
    val targetId: String,

    @Column(columnDefinition = "TEXT")
    val oldValue: String? = null,

    @Column(columnDefinition = "TEXT")
    val newValue: String? = null,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)

