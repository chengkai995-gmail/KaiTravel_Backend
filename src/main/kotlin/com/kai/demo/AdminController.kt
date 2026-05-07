package com.kai.demo

import com.kai.demo.dto.*
import com.kai.demo.entity.*
import com.kai.demo.exception.BusinessException
import com.kai.demo.repository.*
import com.kai.demo.service.AuditLogService
import com.kai.demo.service.UserService
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime

@RestController
@RequestMapping("/api/admin")
class AdminController(
    private val userService: UserService,
    private val auditLogService: AuditLogService,
    private val tourRepo: TourRepository,
    private val tourImageRepo: TourImageRepository,
    private val sectionRepo: HomeSectionRepository,
    private val sectionItemRepo: HomeSectionItemRepository
) {

    // ===== 使用者管理 =====

    @GetMapping("/users")
    fun getAllUsers(): ApiResponse<List<UserResponse>> =
        ApiResponse.success("查詢成功", userService.findAll())

    @PutMapping("/updateRole")
    fun updateRole(@Valid @RequestBody request: UpdateRoleRequest, httpRequest: HttpServletRequest): ApiResponse<Nothing> {
        val operator = httpRequest.getAttribute("userEmail") as String
        val oldRole = userService.getRoleByEmail(request.email)
        userService.updateRole(request.email, request.roleType)
        auditLogService.log(
            operatorEmail = operator, action = "UPDATE_ROLE", targetType = "USER",
            targetId = request.email, oldValue = """{"roleType":"$oldRole"}""",
            newValue = """{"roleType":"${request.roleType}"}"""
        )
        return ApiResponse.success("角色更新成功")
    }

    // ===== 行程管理 =====

    @GetMapping("/tours")
    fun getAllTours(): ApiResponse<List<AdminTourResponse>> {
        val list = tourRepo.findAll().map { it.toAdminResponse() }
        return ApiResponse.success("查詢成功", list)
    }

    @PostMapping("/tours")
    fun addTour(@Valid @RequestBody req: AdminTourRequest, httpRequest: HttpServletRequest): ApiResponse<Nothing> {
        val tour = TourEntity(
            tourCode = req.tourCode, title = req.title, subtitle = req.subtitle,
            country = req.country, city = req.city, region = req.region,
            departureDate = LocalDate.parse(req.departureDate),
            returnDate = req.returnDate?.let { LocalDate.parse(it) },
            days = req.days, nights = req.nights,
            price = req.price, originalPrice = req.originalPrice,
            seatsTotal = req.seatsTotal, seatsAvailable = req.seatsAvailable,
            status = TourStatus.valueOf(req.status),
            coverImageUrl = req.coverImageUrl, description = req.description,
            highlights = req.highlights, tags = req.tags
        )
        val saved = tourRepo.save(tour)
        auditLogService.log(
            operatorEmail = httpRequest.getAttribute("userEmail") as String,
            action = "ADD_TOUR", targetType = "TOUR", targetId = saved.id.toString(),
            newValue = """{"tourCode":"${req.tourCode}","title":"${req.title}"}"""
        )
        return ApiResponse.success("行程新增成功")
    }

    @PutMapping("/tours/{id}")
    fun updateTour(@PathVariable id: Long, @Valid @RequestBody req: AdminTourRequest, httpRequest: HttpServletRequest): ApiResponse<Nothing> {
        val tour = tourRepo.findById(id).orElseThrow { BusinessException("NOT_FOUND", "找不到行程 ID: $id") }
        val old = """{"title":"${tour.title}","price":${tour.price}}"""
        tour.tourCode = req.tourCode; tour.title = req.title; tour.subtitle = req.subtitle
        tour.country = req.country; tour.city = req.city; tour.region = req.region
        tour.departureDate = LocalDate.parse(req.departureDate)
        tour.returnDate = req.returnDate?.let { LocalDate.parse(it) }
        tour.days = req.days; tour.nights = req.nights
        tour.price = req.price; tour.originalPrice = req.originalPrice
        tour.seatsTotal = req.seatsTotal; tour.seatsAvailable = req.seatsAvailable
        tour.status = TourStatus.valueOf(req.status)
        tour.coverImageUrl = req.coverImageUrl; tour.description = req.description
        tour.highlights = req.highlights; tour.tags = req.tags
        tourRepo.save(tour)
        auditLogService.log(
            operatorEmail = httpRequest.getAttribute("userEmail") as String,
            action = "UPDATE_TOUR", targetType = "TOUR", targetId = id.toString(),
            oldValue = old, newValue = """{"title":"${req.title}","price":${req.price}}"""
        )
        return ApiResponse.success("行程更新成功")
    }

    @DeleteMapping("/tours/{id}")
    fun deleteTour(@PathVariable id: Long, httpRequest: HttpServletRequest): ApiResponse<Nothing> {
        val tour = tourRepo.findById(id).orElseThrow { BusinessException("NOT_FOUND", "找不到行程 ID: $id") }
        auditLogService.log(
            operatorEmail = httpRequest.getAttribute("userEmail") as String,
            action = "DELETE_TOUR", targetType = "TOUR", targetId = id.toString(),
            oldValue = """{"tourCode":"${tour.tourCode}","title":"${tour.title}"}"""
        )
        tourRepo.deleteById(id)
        return ApiResponse.success("行程刪除成功")
    }

    // ===== 行程圖片管理 =====

    @GetMapping("/tours/{tourId}/images")
    fun getTourImages(@PathVariable tourId: Long): ApiResponse<List<AdminTourImageResponse>> {
        val images = tourImageRepo.findByTourIdOrderBySort(tourId).map { it.toImageResponse() }
        return ApiResponse.success("查詢成功", images)
    }

    @PostMapping("/tours/{tourId}/images")
    fun addTourImage(@PathVariable tourId: Long, @Valid @RequestBody req: AdminTourImageRequest, httpRequest: HttpServletRequest): ApiResponse<Nothing> {
        val tour = tourRepo.findById(tourId).orElseThrow { BusinessException("NOT_FOUND", "找不到行程 ID: $tourId") }
        val image = TourImageEntity(
            tour = tour, imageUrl = req.imageUrl, altText = req.altText,
            sort = req.sort, isCover = req.isCover
        )
        tourImageRepo.save(image)
        auditLogService.log(
            operatorEmail = httpRequest.getAttribute("userEmail") as String,
            action = "ADD_TOUR_IMAGE", targetType = "TOUR_IMAGE", targetId = tourId.toString(),
            newValue = """{"imageUrl":"${req.imageUrl}","isCover":${req.isCover}}"""
        )
        return ApiResponse.success("圖片新增成功")
    }

    @PutMapping("/tourImages/{id}")
    fun updateTourImage(@PathVariable id: Long, @Valid @RequestBody req: AdminTourImageRequest, httpRequest: HttpServletRequest): ApiResponse<Nothing> {
        val image = tourImageRepo.findById(id).orElseThrow { BusinessException("NOT_FOUND", "找不到圖片 ID: $id") }
        image.imageUrl = req.imageUrl; image.altText = req.altText
        image.sort = req.sort; image.isCover = req.isCover
        tourImageRepo.save(image)
        auditLogService.log(
            operatorEmail = httpRequest.getAttribute("userEmail") as String,
            action = "UPDATE_TOUR_IMAGE", targetType = "TOUR_IMAGE", targetId = id.toString(),
            newValue = """{"imageUrl":"${req.imageUrl}","isCover":${req.isCover}}"""
        )
        return ApiResponse.success("圖片更新成功")
    }

    @DeleteMapping("/tourImages/{id}")
    fun deleteTourImage(@PathVariable id: Long, httpRequest: HttpServletRequest): ApiResponse<Nothing> {
        val image = tourImageRepo.findById(id).orElseThrow { BusinessException("NOT_FOUND", "找不到圖片 ID: $id") }
        auditLogService.log(
            operatorEmail = httpRequest.getAttribute("userEmail") as String,
            action = "DELETE_TOUR_IMAGE", targetType = "TOUR_IMAGE", targetId = id.toString(),
            oldValue = """{"imageUrl":"${image.imageUrl}"}"""
        )
        tourImageRepo.deleteById(id)
        return ApiResponse.success("圖片刪除成功")
    }

    // ===== 首頁區塊管理 =====

    @GetMapping("/sections")
    fun getAllSections(): ApiResponse<List<AdminSectionResponse>> {
        val sections = sectionRepo.findAll().sortedBy { it.sort }.map { s ->
            val items = sectionItemRepo.findAll()
                .filter { it.section.id == s.id }
                .sortedBy { it.sort }
                .map { it.toAdminItemResponse() }
            AdminSectionResponse(
                id = s.id!!, sectionKey = s.sectionKey, sectionType = s.sectionType.name,
                title = s.title, subtitle = s.subtitle, displayLimit = s.displayLimit,
                sort = s.sort, enabled = s.enabled, items = items
            )
        }
        return ApiResponse.success("查詢成功", sections)
    }

    @PostMapping("/sectionItems")
    fun addSectionItem(@Valid @RequestBody req: AdminSectionItemRequest, httpRequest: HttpServletRequest): ApiResponse<Nothing> {
        val section = sectionRepo.findById(req.sectionId).orElseThrow { BusinessException("NOT_FOUND", "找不到區塊 ID: ${req.sectionId}") }
        val targetTour = req.targetTourId?.let { tourRepo.findById(it).orElse(null) }
        val item = HomeSectionItemEntity(
            section = section, itemKey = req.itemKey, title = req.title, subtitle = req.subtitle,
            label = req.label, description = req.description, imageUrl = req.imageUrl,
            targetType = HomeItemTargetType.valueOf(req.targetType),
            targetUrl = req.targetUrl, targetTour = targetTour, targetQuery = req.targetQuery,
            price = req.price, discountPrice = req.discountPrice,
            sort = req.sort, highRecommend = req.highRecommend, isNew = req.isNew,
            onlineAt = OffsetDateTime.parse(req.onlineAt), offlineAt = OffsetDateTime.parse(req.offlineAt),
            enabled = req.enabled
        )
        sectionItemRepo.save(item)
        auditLogService.log(
            operatorEmail = httpRequest.getAttribute("userEmail") as String,
            action = "ADD_SECTION_ITEM", targetType = "SECTION_ITEM", targetId = req.itemKey,
            newValue = """{"title":"${req.title}","targetType":"${req.targetType}"}"""
        )
        return ApiResponse.success("區塊內容新增成功")
    }

    @PutMapping("/sectionItems/{id}")
    fun updateSectionItem(@PathVariable id: Long, @Valid @RequestBody req: AdminSectionItemRequest, httpRequest: HttpServletRequest): ApiResponse<Nothing> {
        val item = sectionItemRepo.findById(id).orElseThrow { BusinessException("NOT_FOUND", "找不到項目 ID: $id") }
        val old = """{"title":"${item.title}","targetType":"${item.targetType}"}"""
        val targetTour = req.targetTourId?.let { tourRepo.findById(it).orElse(null) }
        item.itemKey = req.itemKey; item.title = req.title; item.subtitle = req.subtitle
        item.label = req.label; item.description = req.description; item.imageUrl = req.imageUrl
        item.targetType = HomeItemTargetType.valueOf(req.targetType)
        item.targetUrl = req.targetUrl; item.targetTour = targetTour; item.targetQuery = req.targetQuery
        item.price = req.price; item.discountPrice = req.discountPrice
        item.sort = req.sort; item.highRecommend = req.highRecommend; item.isNew = req.isNew
        item.onlineAt = OffsetDateTime.parse(req.onlineAt); item.offlineAt = OffsetDateTime.parse(req.offlineAt)
        item.enabled = req.enabled
        sectionItemRepo.save(item)
        auditLogService.log(
            operatorEmail = httpRequest.getAttribute("userEmail") as String,
            action = "UPDATE_SECTION_ITEM", targetType = "SECTION_ITEM", targetId = id.toString(),
            oldValue = old, newValue = """{"title":"${req.title}","targetType":"${req.targetType}"}"""
        )
        return ApiResponse.success("區塊內容更新成功")
    }

    @DeleteMapping("/sectionItems/{id}")
    fun deleteSectionItem(@PathVariable id: Long, httpRequest: HttpServletRequest): ApiResponse<Nothing> {
        val item = sectionItemRepo.findById(id).orElseThrow { BusinessException("NOT_FOUND", "找不到項目 ID: $id") }
        auditLogService.log(
            operatorEmail = httpRequest.getAttribute("userEmail") as String,
            action = "DELETE_SECTION_ITEM", targetType = "SECTION_ITEM", targetId = id.toString(),
            oldValue = """{"itemKey":"${item.itemKey}","title":"${item.title}"}"""
        )
        sectionItemRepo.deleteById(id)
        return ApiResponse.success("區塊內容刪除成功")
    }

    // ===== 異動紀錄 =====

    @GetMapping("/auditLogs")
    fun getAuditLogs(): ApiResponse<List<AuditLogResponse>> {
        val logs = auditLogService.findAll().map {
            AuditLogResponse(
                id = it.id!!, operatorEmail = it.operatorEmail, action = it.action,
                targetType = it.targetType, targetId = it.targetId,
                oldValue = it.oldValue, newValue = it.newValue, createdAt = it.createdAt.toString()
            )
        }
        return ApiResponse.success("查詢成功", logs)
    }

    // ===== Mapping helpers =====

    private fun TourEntity.toAdminResponse() = AdminTourResponse(
        id = id!!, tourCode = tourCode, title = title, subtitle = subtitle,
        country = country, city = city, region = region,
        departureDate = departureDate.toString(), returnDate = returnDate?.toString(),
        days = days, nights = nights, price = price, originalPrice = originalPrice,
        seatsTotal = seatsTotal, seatsAvailable = seatsAvailable,
        status = status.name, coverImageUrl = coverImageUrl,
        description = description, highlights = highlights, tags = tags,
        createdAt = createdAt.toString(), updatedAt = updatedAt.toString()
    )

    private fun TourImageEntity.toImageResponse() = AdminTourImageResponse(
        id = id!!, imageUrl = imageUrl, altText = altText, sort = sort, isCover = isCover
    )

    private fun HomeSectionItemEntity.toItemResponse() = HomeSectionItemResponse(
        itemKey = itemKey, title = title, subtitle = subtitle,
        label = label, description = description, imageUrl = imageUrl,
        targetType = targetType.name, targetUrl = targetUrl,
        targetTourCode = targetTour?.tourCode, targetQuery = targetQuery,
        price = price, discountPrice = discountPrice, sort = sort,
        highRecommend = highRecommend, isNew = isNew
    )

    private fun HomeSectionItemEntity.toAdminItemResponse() = AdminSectionItemResponse(
        id = id!!, itemKey = itemKey, title = title, subtitle = subtitle,
        label = label, description = description, imageUrl = imageUrl,
        targetType = targetType.name, targetUrl = targetUrl,
        targetTourId = targetTour?.id, targetQuery = targetQuery,
        price = price, discountPrice = discountPrice, sort = sort,
        highRecommend = highRecommend, isNew = isNew,
        onlineAt = onlineAt.toString(), offlineAt = offlineAt.toString(), enabled = enabled
    )
}

// ===== Admin Request/Response DTOs =====

data class AdminTourRequest(
    val tourCode: String,
    val title: String,
    val subtitle: String? = null,
    val country: String,
    val city: String? = null,
    val region: String? = null,
    val departureDate: String,
    val returnDate: String? = null,
    val days: Int,
    val nights: Int? = null,
    val price: BigDecimal,
    val originalPrice: BigDecimal? = null,
    val seatsTotal: Int,
    val seatsAvailable: Int,
    val status: String = "AVAILABLE",
    val coverImageUrl: String,
    val description: String? = null,
    val highlights: List<String>? = null,
    val tags: List<String>? = null
)

data class AdminSectionResponse(
    val id: Long,
    val sectionKey: String,
    val sectionType: String,
    val title: String,
    val subtitle: String?,
    val displayLimit: Int,
    val sort: Int,
    val enabled: Boolean,
    val items: List<AdminSectionItemResponse>
)

data class AdminSectionItemResponse(
    val id: Long,
    val itemKey: String,
    val title: String,
    val subtitle: String?,
    val label: String?,
    val description: String?,
    val imageUrl: String,
    val targetType: String,
    val targetUrl: String?,
    val targetTourId: Long?,
    val targetQuery: Map<String, Any>?,
    val price: BigDecimal?,
    val discountPrice: BigDecimal?,
    val sort: Int,
    val highRecommend: Boolean,
    val isNew: Boolean,
    val onlineAt: String,
    val offlineAt: String,
    val enabled: Boolean
)

data class AdminSectionItemRequest(
    val sectionId: Long,
    val itemKey: String,
    val title: String,
    val subtitle: String? = null,
    val label: String? = null,
    val description: String? = null,
    val imageUrl: String,
    val targetType: String = "NONE",
    val targetUrl: String? = null,
    val targetTourId: Long? = null,
    val targetQuery: Map<String, Any>? = null,
    val price: BigDecimal? = null,
    val discountPrice: BigDecimal? = null,
    val sort: Int = 0,
    val highRecommend: Boolean = false,
    val isNew: Boolean = false,
    val onlineAt: String,
    val offlineAt: String,
    val enabled: Boolean = true
)

data class AdminTourImageResponse(
    val id: Long,
    val imageUrl: String,
    val altText: String?,
    val sort: Int,
    val isCover: Boolean
)

data class AdminTourImageRequest(
    val imageUrl: String,
    val altText: String? = null,
    val sort: Int = 0,
    val isCover: Boolean = false
)

// ===== 訂單管理 (Admin) =====

@RestController
@RequestMapping("/api/admin/orders")
class AdminOrderController(
    private val orderRepository: OrderRepository,
    private val tourRepository: TourRepository,
    private val auditLogService: AuditLogService
) {

    @GetMapping
    fun getAllOrders(
        @RequestParam(required = false) status: String?,
        @RequestParam(required = false) orderNo: String?
    ): ApiResponse<List<AdminOrderResponse>> {
        val orders = if (!status.isNullOrBlank()) {
            val s = OrderStatus.valueOf(status.uppercase())
            orderRepository.findAll().filter { it.status == s }
        } else if (!orderNo.isNullOrBlank()) {
            listOfNotNull(orderRepository.findByOrderNo(orderNo))
        } else {
            orderRepository.findAll()
        }

        val result = orders.sortedByDescending { it.createdAt }.map { it.toAdminResponse() }
        return ApiResponse.success("success", result)
    }

    @GetMapping("/{orderNo}")
    fun getOrder(@PathVariable orderNo: String): ApiResponse<AdminOrderResponse> {
        val order = orderRepository.findByOrderNo(orderNo)
            ?: return ApiResponse.error("找不到訂單", "ORDER_NOT_FOUND")
        return ApiResponse.success("success", order.toAdminResponse())
    }

    @PostMapping("/{orderNo}/refund")
    fun refundOrder(
        @PathVariable orderNo: String,
        request: HttpServletRequest
    ): ApiResponse<AdminOrderResponse> {
        val order = orderRepository.findByOrderNo(orderNo)
            ?: return ApiResponse.error("找不到訂單", "ORDER_NOT_FOUND")

        if (order.status != OrderStatus.PAID) {
            return ApiResponse.error("只有已付款的訂單可以退款，目前: ${order.status}", "INVALID_STATUS")
        }

        order.status = OrderStatus.REFUNDED
        order.cancelledAt = OffsetDateTime.now()
        order.cancelReason = "管理員手動退款"

        // 歸還席位
        tourRepository.findById(order.tourId).ifPresent { tour ->
            tour.seatsAvailable += order.quantity
        }

        orderRepository.save(order)

        val operatorEmail = request.getAttribute("userEmail") as? String ?: "admin"
        auditLogService.log(operatorEmail, "REFUND_ORDER", "ORDER", orderNo, "PAID", "REFUNDED")

        return ApiResponse.success("退款成功", order.toAdminResponse())
    }

    private fun OrderEntity.toAdminResponse() = AdminOrderResponse(
        id = id!!,
        orderNo = orderNo,
        userId = userId,
        tourCode = tourCode,
        tourTitle = tourTitle,
        quantity = quantity,
        unitPrice = unitPrice,
        totalAmount = totalAmount,
        status = status.name,
        paidAt = paidAt?.toString(),
        cancelledAt = cancelledAt?.toString(),
        cancelReason = cancelReason,
        paymentId = paymentId,
        expireAt = expireAt.toString(),
        createdAt = createdAt.toString(),
        updatedAt = updatedAt.toString()
    )
}

data class AdminOrderResponse(
    val id: Long,
    val orderNo: String,
    val userId: Long,
    val tourCode: String,
    val tourTitle: String,
    val quantity: Int,
    val unitPrice: BigDecimal,
    val totalAmount: BigDecimal,
    val status: String,
    val paidAt: String?,
    val cancelledAt: String?,
    val cancelReason: String?,
    val paymentId: String?,
    val expireAt: String,
    val createdAt: String,
    val updatedAt: String
)
