package com.kai.demo.repository

import com.kai.demo.entity.TourImageEntity
import org.springframework.data.jpa.repository.JpaRepository

interface TourImageRepository : JpaRepository<TourImageEntity, Long> {
    fun findByTourIdOrderBySort(tourId: Long): List<TourImageEntity>
}

