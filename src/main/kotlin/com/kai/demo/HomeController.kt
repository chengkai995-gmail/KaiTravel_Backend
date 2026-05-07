package com.kai.demo

import com.kai.demo.dto.*
import com.kai.demo.repository.HomeSectionItemRepository
import com.kai.demo.repository.HomeSectionRepository
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.*
import java.time.OffsetDateTime

@Tag(name = "首頁", description = "App 首頁資料（Banner、推薦區塊）")
@RestController
@RequestMapping("/api/home")
class HomeController(
    private val sectionRepo: HomeSectionRepository,
    private val itemRepo: HomeSectionItemRepository
) {

    @Operation(summary = "取得首頁資料", description = "回傳所有啟用中的首頁區塊與其項目，已依 sort 排序並過濾上下線時間")
    @GetMapping
    fun getHome(): ApiResponse<Map<String, List<HomeSectionResponse>>> {
        val now = OffsetDateTime.now()
        val sections = sectionRepo.findByEnabledTrueOrderBySort().map { s ->
            val items = itemRepo
                .findBySectionIdAndEnabledTrueAndOnlineAtBeforeAndOfflineAtAfterOrderBySort(s.id!!, now, now)
                .take(s.displayLimit)
                .map { it.toResponse() }
            s.toResponse(items)
        }
        return ApiResponse.success("success", mapOf("sections" to sections))
    }

    private fun com.kai.demo.entity.HomeSectionEntity.toResponse(items: List<HomeSectionItemResponse>) =
        HomeSectionResponse(
            sectionKey = sectionKey,
            sectionType = sectionType.name,
            title = title,
            subtitle = subtitle,
            items = items
        )

    private fun com.kai.demo.entity.HomeSectionItemEntity.toResponse() =
        HomeSectionItemResponse(
            itemKey = itemKey,
            title = title,
            subtitle = subtitle,
            label = label,
            description = description,
            imageUrl = imageUrl,
            targetType = targetType.name,
            targetUrl = targetUrl,
            targetTourCode = targetTour?.tourCode,
            targetQuery = targetQuery,
            price = price,
            discountPrice = discountPrice,
            sort = sort,
            highRecommend = highRecommend,
            isNew = isNew
        )
}
