package com.kai.demo.repository

import com.kai.demo.entity.UserProfileEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<UserProfileEntity, Long> {
    fun existsByName(name: String): Boolean
    fun existsByEmail(email: String): Boolean
    fun findByEmail(email: String): UserProfileEntity?
}
