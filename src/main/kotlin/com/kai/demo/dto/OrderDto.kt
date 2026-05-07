package com.kai.demo.dto
import java.math.BigDecimal
data class CreateOrderRequest(
    val tourCode: String,
    val quantity: Int,
    val idempotencyKey: String
)
data class CancelOrderRequest(
    val reason: String? = null
)
data class PaymentCallbackRequest(
    val orderNo: String,
    val paymentId: String,
    val success: Boolean,
    val failReason: String? = null
)
data class OrderResponse(
    val orderNo: String,
    val tourCode: String,
    val tourTitle: String,
    val quantity: Int,
    val unitPrice: BigDecimal,
    val totalAmount: BigDecimal,
    val status: String,
    val paidAt: String?,
    val cancelledAt: String?,
    val cancelReason: String?,
    val expireAt: String,
    val createdAt: String
)
data class OrderListResponse(
    val items: List<OrderResponse>,
    val page: Int,
    val pageSize: Int,
    val totalCount: Long,
    val hasNextPage: Boolean
)
