package com.kai.demo.repository

import com.kai.demo.entity.HomeSectionEntity
import org.springframework.data.jpa.repository.JpaRepository

interface HomeSectionRepository : JpaRepository<HomeSectionEntity, Long> {
    fun findByEnabledTrueOrderBySort(): List<HomeSectionEntity>
}

