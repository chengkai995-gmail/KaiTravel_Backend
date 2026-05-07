package com.kai.demo

import com.kai.demo.dto.*
import com.kai.demo.entity.TourStatus
import com.kai.demo.repository.TourImageRepository
import com.kai.demo.repository.TourRepository
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.data.domain.PageRequest
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@Tag(name = "行程", description = "旅遊行程搜尋與詳情")
@RestController
@RequestMapping("/api/tours")
class TourController(
    private val tourRepo: TourRepository,
    private val tourImageRepo: TourImageRepository
) {

    /** 搜尋行程（分頁） */
    @Operation(summary = "搜尋行程", description = "支援關鍵字、國家、價格區間篩選，回傳分頁結果")
    @GetMapping
    fun searchTours(
        @Parameter(description = "關鍵字，搜尋行程標題或城市", example = "東京") @RequestParam(required = false) keyword: String?,
        @Parameter(description = "篩選國家", example = "日本") @RequestParam(required = false) country: String?,
        @Parameter(description = "最低價格", example = "30000") @RequestParam(required = false) minPrice: BigDecimal?,
        @Parameter(description = "最高價格", example = "60000") @RequestParam(required = false) maxPrice: BigDecimal?,
        @Parameter(description = "頁碼（從 1 開始）", example = "1") @RequestParam(defaultValue = "1") page: Int,
        @Parameter(description = "每頁筆數", example = "20") @RequestParam(defaultValue = "20") pageSize: Int
    ): ApiResponse<TourListResponse> {
        val pageable = PageRequest.of(page - 1, pageSize)
        val result = tourRepo.search(TourStatus.AVAILABLE, country, keyword, minPrice, maxPrice, pageable)
        val items = result.content.map {
            TourListItem(
                tourCode = it.tourCode,
                title = it.title,
                country = it.country,
                city = it.city,
                departureDate = it.departureDate.toString(),
                days = it.days,
                price = it.price,
                originalPrice = it.originalPrice,
                seatsAvailable = it.seatsAvailable,
                status = it.status.name,
                coverImageUrl = it.coverImageUrl
            )
        }
        return ApiResponse.success("success", TourListResponse(
            items = items,
            page = page,
            pageSize = pageSize,
            totalCount = result.totalElements,
            hasNextPage = result.hasNext()
        ))
    }

    /** 用 tourCode 取得行程詳情（含圖片） */
    @Operation(summary = "取得行程詳情", description = "用 tourCode 取得行程完整資料（含圖片輪播）")
    @GetMapping("/{tourCode}")
    fun getTourDetail(
        @Parameter(description = "行程代碼", example = "JP-TYO-001") @PathVariable tourCode: String
    ): ApiResponse<TourDetailResponse> {
        val tour = tourRepo.findByTourCode(tourCode)
            ?: return ApiResponse.error("找不到行程: $tourCode", "NOT_FOUND")
        val images = tourImageRepo.findByTourIdOrderBySort(tour.id!!).map {
            TourImageResponse(imageUrl = it.imageUrl, altText = it.altText, sort = it.sort, isCover = it.isCover)
        }
        return ApiResponse.success("success", TourDetailResponse(
            tourCode = tour.tourCode,
            title = tour.title,
            subtitle = tour.subtitle,
            country = tour.country,
            city = tour.city,
            region = tour.region,
            departureDate = tour.departureDate.toString(),
            returnDate = tour.returnDate?.toString(),
            days = tour.days,
            nights = tour.nights,
            price = tour.price,
            originalPrice = tour.originalPrice,
            seatsTotal = tour.seatsTotal,
            seatsAvailable = tour.seatsAvailable,
            status = tour.status.name,
            coverImageUrl = tour.coverImageUrl,
            description = tour.description,
            highlights = tour.highlights,
            tags = tour.tags,
            images = images
        ))
    }
}
