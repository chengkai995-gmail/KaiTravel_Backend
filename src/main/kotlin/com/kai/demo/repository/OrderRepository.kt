package com.kai.demo.repository

import com.kai.demo.entity.OrderEntity
import com.kai.demo.entity.OrderStatus
import jakarta.persistence.LockModeType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query

interface OrderRepository : JpaRepository<OrderEntity, Long> {

    fun findByIdempotencyKey(idempotencyKey: String): OrderEntity?

    fun findByOrderNo(orderNo: String): OrderEntity?

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM OrderEntity o WHERE o.orderNo = :orderNo")
    fun findByOrderNoForUpdate(orderNo: String): OrderEntity?

    fun findByUserIdOrderByCreatedAtDesc(userId: Long, pageable: Pageable): Page<OrderEntity>

    fun findByUserIdAndTourIdAndStatusIn(userId: Long, tourId: Long, statuses: List<OrderStatus>): List<OrderEntity>

    fun findByStatusAndExpireAtBefore(status: OrderStatus, expireAt: java.time.OffsetDateTime): List<OrderEntity>
}

