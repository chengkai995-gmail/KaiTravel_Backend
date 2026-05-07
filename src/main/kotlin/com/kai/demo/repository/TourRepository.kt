package com.kai.demo.repository

import com.kai.demo.entity.TourEntity
import com.kai.demo.entity.TourStatus
import jakarta.persistence.LockModeType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query

interface TourRepository : JpaRepository<TourEntity, Long> {
    fun findByStatusOrderByDepartureDate(status: TourStatus): List<TourEntity>
    fun findByTourCode(tourCode: String): TourEntity?

    @Query("""
        SELECT t FROM TourEntity t
        WHERE t.status = :status
          AND (:country IS NULL OR t.country = :country)
          AND (:keyword IS NULL OR t.title LIKE CONCAT('%', CAST(:keyword AS string), '%')
               OR t.city LIKE CONCAT('%', CAST(:keyword AS string), '%'))
          AND (:minPrice IS NULL OR t.price >= :minPrice)
          AND (:maxPrice IS NULL OR t.price <= :maxPrice)
        ORDER BY t.departureDate
    """)
    fun search(
        status: TourStatus?,
        country: String?,
        keyword: String?,
        minPrice: java.math.BigDecimal?,
        maxPrice: java.math.BigDecimal?,
        pageable: Pageable
    ): Page<TourEntity>

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TourEntity t WHERE t.id = :id")
    fun findByIdForUpdate(id: Long): TourEntity?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TourEntity t WHERE t.tourCode = :tourCode")
    fun findByTourCodeForUpdate(tourCode: String): TourEntity?
}
