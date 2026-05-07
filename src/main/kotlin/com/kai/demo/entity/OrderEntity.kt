package com.kai.demo.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.OffsetDateTime

@Entity
@Table(
    name = "orders",
    indexes = [
        Index(name = "idx_orders_user_id", columnList = "user_id"),
        Index(name = "idx_orders_order_no", columnList = "order_no", unique = true),
        Index(name = "idx_orders_idempotency_key", columnList = "idempotency_key", unique = true),
        Index(name = "idx_orders_status", columnList = "status"),
        Index(name = "idx_orders_expire_at", columnList = "expire_at")
    ]
)
class OrderEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "order_no", nullable = false, unique = true, length = 32)
    val orderNo: String,

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 64)
    val idempotencyKey: String,

    @Column(name = "user_id", nullable = false)
    val userId: Long,

    @Column(name = "tour_id", nullable = false)
    val tourId: Long,

    @Column(name = "tour_code", nullable = false, length = 50)
    val tourCode: String,

    @Column(name = "tour_title", nullable = false, length = 200)
    val tourTitle: String,

    @Column(nullable = false)
    var quantity: Int,

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    val unitPrice: BigDecimal,

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    val totalAmount: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var status: OrderStatus = OrderStatus.PENDING,

    @Column(name = "paid_at")
    var paidAt: OffsetDateTime? = null,

    @Column(name = "cancelled_at")
    var cancelledAt: OffsetDateTime? = null,

    @Column(name = "cancel_reason", length = 500)
    var cancelReason: String? = null,

    @Column(name = "payment_id", length = 100)
    var paymentId: String? = null,

    @Column(name = "expire_at", nullable = false)
    val expireAt: OffsetDateTime,

    @Version
    var version: Long = 0,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: OffsetDateTime = OffsetDateTime.now()
) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = OffsetDateTime.now()
    }
}

