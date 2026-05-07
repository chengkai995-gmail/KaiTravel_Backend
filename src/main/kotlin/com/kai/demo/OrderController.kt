package com.kai.demo

import com.kai.demo.dto.*
import com.kai.demo.service.OrderService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import org.springframework.web.bind.annotation.*

@Tag(name = "訂單", description = "訂單管理 API")
@RestController
@RequestMapping("/api/orders")
class OrderController(
    private val orderService: OrderService
) {

    @Operation(summary = "建立訂單", description = "下單預訂行程，需帶 idempotencyKey 防止重複下單")
    @PostMapping
    fun createOrder(
        request: HttpServletRequest,
        @RequestBody body: CreateOrderRequest
    ): ApiResponse<OrderResponse> {
        val email = request.getAttribute("userEmail") as String
        val result = orderService.createOrder(email, body)
        return ApiResponse.success("訂單建立成功", result)
    }

    @Operation(summary = "查詢我的訂單列表")
    @GetMapping
    fun getMyOrders(
        request: HttpServletRequest,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "20") pageSize: Int
    ): ApiResponse<OrderListResponse> {
        val email = request.getAttribute("userEmail") as String
        val result = orderService.getMyOrders(email, page, pageSize)
        return ApiResponse.success("success", result)
    }

    @Operation(summary = "查詢單一訂單詳情")
    @GetMapping("/{orderNo}")
    fun getOrder(
        request: HttpServletRequest,
        @PathVariable orderNo: String
    ): ApiResponse<OrderResponse> {
        val email = request.getAttribute("userEmail") as String
        val result = orderService.getOrder(email, orderNo)
        return ApiResponse.success("success", result)
    }

    @Operation(summary = "取消訂單", description = "只有待付款(PENDING)狀態可取消")
    @PostMapping("/{orderNo}/cancel")
    fun cancelOrder(
        request: HttpServletRequest,
        @PathVariable orderNo: String,
        @RequestBody(required = false) body: CancelOrderRequest?
    ): ApiResponse<OrderResponse> {
        val email = request.getAttribute("userEmail") as String
        val result = orderService.cancelOrder(email, orderNo, body ?: CancelOrderRequest())
        return ApiResponse.success("訂單已取消", result)
    }

    @Operation(summary = "申請退款", description = "只有已付款(PAID)狀態可退款")
    @PostMapping("/{orderNo}/refund")
    fun refundOrder(
        request: HttpServletRequest,
        @PathVariable orderNo: String
    ): ApiResponse<OrderResponse> {
        val email = request.getAttribute("userEmail") as String
        val result = orderService.refundOrder(email, orderNo)
        return ApiResponse.success("退款申請成功", result)
    }

    @Operation(summary = "付款回呼（模擬金流通知）", description = "金流系統回呼通知付款結果")
    @PostMapping("/payment/callback")
    fun paymentCallback(
        @RequestBody body: PaymentCallbackRequest
    ): ApiResponse<OrderResponse> {
        val result = orderService.processPaymentCallback(body)
        return ApiResponse.success("付款處理完成", result)
    }
}

