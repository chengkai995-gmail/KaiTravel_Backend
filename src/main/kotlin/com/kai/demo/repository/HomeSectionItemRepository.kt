package com.kai.demo.repository

import com.kai.demo.entity.HomeSectionItemEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.time.OffsetDateTime

interface HomeSectionItemRepository : JpaRepository<HomeSectionItemEntity, Long> {
    fun findBySectionIdAndEnabledTrueAndOnlineAtBeforeAndOfflineAtAfterOrderBySort(
        sectionId: Long,
        now1: OffsetDateTime,
        now2: OffsetDateTime
    ): List<HomeSectionItemEntity>
}

