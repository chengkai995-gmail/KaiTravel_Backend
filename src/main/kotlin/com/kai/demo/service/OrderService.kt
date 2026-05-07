package com.kai.demo.service

import com.kai.demo.dto.*
import com.kai.demo.entity.OrderEntity
import com.kai.demo.entity.OrderStatus
import com.kai.demo.entity.TourStatus
import com.kai.demo.exception.BusinessException
import com.kai.demo.repository.OrderRepository
import com.kai.demo.repository.TourRepository
import com.kai.demo.repository.UserRepository
import org.springframework.data.domain.PageRequest
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val tourRepository: TourRepository,
    private val userRepository: UserRepository
) {

    @Transactional
    fun createOrder(email: String, request: CreateOrderRequest): OrderResponse {
        orderRepository.findByIdempotencyKey(request.idempotencyKey)?.let {
            return it.toResponse()
        }

        val user = userRepository.findByEmail(email)
            ?: throw BusinessException(code = "USER_NOT_FOUND", message = "找不到使用者")

        val tour = tourRepository.findByTourCodeForUpdate(request.tourCode)
            ?: throw BusinessException(code = "TOUR_NOT_FOUND", message = "找不到行程")

        if (tour.status != TourStatus.AVAILABLE) {
            throw BusinessException(code = "TOUR_NOT_AVAILABLE", message = "此行程目前不開放預訂")
        }

        if (request.quantity <= 0) {
            throw BusinessException(code = "INVALID_QUANTITY", message = "數量必須大於 0")
        }

        if (tour.seatsAvailable < request.quantity) {
            throw BusinessException(code = "SEATS_NOT_ENOUGH", message = "席位不足，剩餘 ${tour.seatsAvailable} 位")
        }

        tour.seatsAvailable -= request.quantity

        val order = OrderEntity(
            orderNo = generateOrderNo(),
            idempotencyKey = request.idempotencyKey,
            userId = user.id!!,
            tourId = tour.id!!,
            tourCode = tour.tourCode,
            tourTitle = tour.title,
            quantity = request.quantity,
            unitPrice = tour.price,
            totalAmount = tour.price.multiply(request.quantity.toBigDecimal()),
            status = OrderStatus.PENDING,
            expireAt = OffsetDateTime.now().plusMinutes(30)
        )

        val saved = orderRepository.save(order)
        return saved.toResponse()
    }

    @Transactional
    fun cancelOrder(email: String, orderNo: String, request: CancelOrderRequest): OrderResponse {
        val user = userRepository.findByEmail(email)
            ?: throw BusinessException(code = "USER_NOT_FOUND", message = "找不到使用者")

        val order = orderRepository.findByOrderNoForUpdate(orderNo)
            ?: throw BusinessException(code = "ORDER_NOT_FOUND", message = "找不到訂單")

        if (order.userId != user.id) {
            throw BusinessException(code = "FORBIDDEN", message = "無權操作此訂單")
        }

        if (order.status != OrderStatus.PENDING) {
            throw BusinessException(code = "INVALID_STATUS", message = "只有待付款的訂單可以取消，目前狀態: ${order.status}")
        }

        order.status = OrderStatus.CANCELLED
        order.cancelledAt = OffsetDateTime.now()
        order.cancelReason = request.reason ?: "用戶主動取消"

        restoreSeats(order.tourId, order.quantity)
        return order.toResponse()
    }

    @Transactional
    fun processPaymentCallback(request: PaymentCallbackRequest): OrderResponse {
        val order = orderRepository.findByOrderNoForUpdate(request.orderNo)
            ?: throw BusinessException(code = "ORDER_NOT_FOUND", message = "找不到訂單")

        if (order.status == OrderStatus.PAID) {
            return order.toResponse()
        }

        if (order.status != OrderStatus.PENDING) {
            throw BusinessException(code = "INVALID_STATUS", message = "訂單狀態不允許付款，目前: ${order.status}")
        }

        if (OffsetDateTime.now().isAfter(order.expireAt)) {
            order.status = OrderStatus.EXPIRED
            restoreSeats(order.tourId, order.quantity)
            throw BusinessException(code = "ORDER_EXPIRED", message = "訂單已逾期")
        }

        if (request.success) {
            order.status = OrderStatus.PAID
            order.paidAt = OffsetDateTime.now()
            order.paymentId = request.paymentId
        } else {
            order.status = OrderStatus.FAILED
            order.cancelReason = request.failReason ?: "付款失敗"
            restoreSeats(order.tourId, order.quantity)
        }

        return order.toResponse()
    }

    @Transactional
    fun refundOrder(email: String, orderNo: String): OrderResponse {
        val user = userRepository.findByEmail(email)
            ?: throw BusinessException(code = "USER_NOT_FOUND", message = "找不到使用者")

        val order = orderRepository.findByOrderNoForUpdate(orderNo)
            ?: throw BusinessException(code = "ORDER_NOT_FOUND", message = "找不到訂單")

        if (order.userId != user.id) {
            throw BusinessException(code = "FORBIDDEN", message = "無權操作此訂單")
        }

        if (order.status != OrderStatus.PAID) {
            throw BusinessException(code = "INVALID_STATUS", message = "只有已付款的訂單可以退款，目前: ${order.status}")
        }

        order.status = OrderStatus.REFUNDED
        order.cancelledAt = OffsetDateTime.now()
        order.cancelReason = "用戶申請退款"

        restoreSeats(order.tourId, order.quantity)
        return order.toResponse()
    }

    fun getOrder(email: String, orderNo: String): OrderResponse {
        val user = userRepository.findByEmail(email)
            ?: throw BusinessException(code = "USER_NOT_FOUND", message = "找不到使用者")

        val order = orderRepository.findByOrderNo(orderNo)
            ?: throw BusinessException(code = "ORDER_NOT_FOUND", message = "找不到訂單")

        if (order.userId != user.id) {
            throw BusinessException(code = "FORBIDDEN", message = "無權查看此訂單")
        }

        return order.toResponse()
    }

    fun getMyOrders(email: String, page: Int, pageSize: Int): OrderListResponse {
        val user = userRepository.findByEmail(email)
            ?: throw BusinessException(code = "USER_NOT_FOUND", message = "找不到使用者")

        val pageable = PageRequest.of(page - 1, pageSize)
        val result = orderRepository.findByUserIdOrderByCreatedAtDesc(user.id!!, pageable)

        return OrderListResponse(
            items = result.content.map { it.toResponse() },
            page = page,
            pageSize = pageSize,
            totalCount = result.totalElements,
            hasNextPage = result.hasNext()
        )
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    fun cancelExpiredOrders() {
        val expired = orderRepository.findByStatusAndExpireAtBefore(OrderStatus.PENDING, OffsetDateTime.now())
        expired.forEach { order ->
            order.status = OrderStatus.EXPIRED
            order.cancelReason = "逾期未付款，系統自動取消"
            restoreSeats(order.tourId, order.quantity)
        }
    }

    private fun restoreSeats(tourId: Long, quantity: Int) {
        tourRepository.findById(tourId).ifPresent { tour ->
            tour.seatsAvailable += quantity
        }
    }

    private fun generateOrderNo(): String {
        val timestamp = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(OffsetDateTime.now())
        val random = UUID.randomUUID().toString().take(8).uppercase()
        return "ORD${timestamp}${random}"
    }

    private fun OrderEntity.toResponse() = OrderResponse(
        orderNo = orderNo,
        tourCode = tourCode,
        tourTitle = tourTitle,
        quantity = quantity,
        unitPrice = unitPrice,
        totalAmount = totalAmount,
        status = status.name,
        paidAt = paidAt?.toString(),
        cancelledAt = cancelledAt?.toString(),
        cancelReason = cancelReason,
        expireAt = expireAt.toString(),
        createdAt = createdAt.toString()
    )
}
