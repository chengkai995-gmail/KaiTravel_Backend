package com.kai.demo.entity

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "users")
class UserProfileEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var roleType: RoleType = RoleType.USER,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: UserStatus = UserStatus.ACTIVE,

    @Column(nullable = false, unique = true)
    var name: String,

    @Column(nullable = false, unique = true)
    var email: String,

    @Column(nullable = false)
    var passwordHash: String,

    @Column(nullable = false)
    var emailVerified: Boolean = false,

    @Column(nullable = true)
    var phone: String = "",

    @Column(nullable = true)
    var birthday: LocalDate? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    var gender: Gender? = null,

    @Column(nullable = true)
    var address: String = "",

    @Column(nullable = true)
    var city: String = "",

    @Column(nullable = true)
    var postCode: String = "",

    @Column(nullable = false)
    var marketingConsent: Boolean = false,

    @Column(nullable = true)
    var lastLoginAt: LocalDateTime? = null,

    @Column(nullable = true)
    var lastPasswordChangedAt: LocalDateTime? = null,

    @Column(nullable = false)
    var failedLoginCount: Int = 0,

    @Column(nullable = true)
    var lockedUntil: LocalDateTime? = null,

    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = true)
    var deletedAt: LocalDateTime? = null
)