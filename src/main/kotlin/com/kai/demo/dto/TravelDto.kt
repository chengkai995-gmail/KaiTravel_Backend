package com.kai.demo.dto

import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal

// ===== Home Section =====

@Schema(description = "首頁區塊")
data class HomeSectionResponse(
    @Schema(description = "區塊唯一識別 key", example = "main_banner")
    val sectionKey: String,
    @Schema(description = "區塊類型", example = "BANNER", allowableValues = ["BANNER","CAMPAIGN","TOUR_RECOMMEND","DESTINATION","FLASH_SALE"])
    val sectionType: String,
    @Schema(description = "區塊標題", example = "首頁輪播")
    val title: String,
    @Schema(description = "區塊副標題", example = "精選高人氣旅遊商品")
    val subtitle: String?,
    @Schema(description = "區塊內的項目列表")
    val items: List<HomeSectionItemResponse>
)

@Schema(description = "首頁區塊內容項目（Banner/卡片）")
data class HomeSectionItemResponse(
    @Schema(description = "項目唯一 key", example = "banner-japan-spring")
    val itemKey: String,
    @Schema(description = "項目標題", example = "日本春季賞櫻早鳥")
    val title: String,
    @Schema(description = "項目副標題", example = "東京、大阪、京都精選行程")
    val subtitle: String?,
    @Schema(description = "角標/標籤文字", example = "早鳥優惠")
    val label: String?,
    @Schema(description = "項目描述文字")
    val description: String?,
    @Schema(description = "圖片 URL", example = "https://picsum.photos/seed/travel-landscape-001/1200/800")
    val imageUrl: String,
    @Schema(description = "點擊目標類型", example = "TOUR_DETAIL", allowableValues = ["WEB_URL","TOUR_DETAIL","TOUR_LIST","NONE"])
    val targetType: String,
    @Schema(description = "當 targetType=WEB_URL 時的網址")
    val targetUrl: String?,
    @Schema(description = "當 targetType=TOUR_DETAIL 時，對應行程的 tourCode", example = "JP-TYO-001")
    val targetTourCode: String?,
    @Schema(description = "當 targetType=TOUR_LIST 時，搜尋條件 JSON", example = """{"country":"日本","keyword":"賞櫻"}""")
    val targetQuery: Map<String, Any>?,
    @Schema(description = "顯示價格（元）", example = "39900")
    val price: BigDecimal?,
    @Schema(description = "折扣價（元）", example = "35900")
    val discountPrice: BigDecimal?,
    @Schema(description = "排序順序，數字越小越前面", example = "1")
    val sort: Int,
    @Schema(description = "是否為推薦項目")
    val highRecommend: Boolean,
    @Schema(description = "是否為新品")
    val isNew: Boolean
)

// ===== Tour List (搜尋結果) =====

@Schema(description = "行程搜尋結果（分頁）")
data class TourListResponse(
    @Schema(description = "行程列表")
    val items: List<TourListItem>,
    @Schema(description = "目前頁碼", example = "1")
    val page: Int,
    @Schema(description = "每頁筆數", example = "20")
    val pageSize: Int,
    @Schema(description = "總筆數", example = "80")
    val totalCount: Long,
    @Schema(description = "是否有下一頁")
    val hasNextPage: Boolean
)

@Schema(description = "行程列表項目（搜尋結果用）")
data class TourListItem(
    @Schema(description = "行程代碼，用於取得詳情", example = "JP-TYO-001")
    val tourCode: String,
    @Schema(description = "行程名稱", example = "東京迪士尼親子五日")
    val title: String,
    @Schema(description = "國家", example = "日本")
    val country: String,
    @Schema(description = "城市", example = "東京")
    val city: String?,
    @Schema(description = "出發日期 (yyyy-MM-dd)", example = "2026-06-21")
    val departureDate: String,
    @Schema(description = "天數", example = "5")
    val days: Int,
    @Schema(description = "售價（元）", example = "39900")
    val price: BigDecimal,
    @Schema(description = "原價（元），用於顯示刪除線", example = "45900")
    val originalPrice: BigDecimal?,
    @Schema(description = "剩餘座位數", example = "12")
    val seatsAvailable: Int,
    @Schema(description = "狀態", example = "AVAILABLE", allowableValues = ["AVAILABLE","SOLD_OUT","CLOSED"])
    val status: String,
    @Schema(description = "封面圖片 URL")
    val coverImageUrl: String
)

// ===== Tour Detail =====

@Schema(description = "行程詳情")
data class TourDetailResponse(
    @Schema(description = "行程代碼", example = "JP-TYO-001")
    val tourCode: String,
    @Schema(description = "行程名稱", example = "東京迪士尼親子五日")
    val title: String,
    @Schema(description = "副標題", example = "暢遊東京市區與迪士尼")
    val subtitle: String?,
    @Schema(description = "國家", example = "日本")
    val country: String,
    @Schema(description = "城市", example = "東京")
    val city: String?,
    @Schema(description = "地區", example = "關東")
    val region: String?,
    @Schema(description = "出發日期 (yyyy-MM-dd)", example = "2026-06-21")
    val departureDate: String,
    @Schema(description = "回程日期 (yyyy-MM-dd)", example = "2026-06-25")
    val returnDate: String?,
    @Schema(description = "天數", example = "5")
    val days: Int,
    @Schema(description = "夜數", example = "4")
    val nights: Int?,
    @Schema(description = "售價（元）", example = "39900")
    val price: BigDecimal,
    @Schema(description = "原價（元）", example = "45900")
    val originalPrice: BigDecimal?,
    @Schema(description = "總座位數", example = "30")
    val seatsTotal: Int,
    @Schema(description = "剩餘座位數", example = "12")
    val seatsAvailable: Int,
    @Schema(description = "狀態", example = "AVAILABLE")
    val status: String,
    @Schema(description = "封面圖片 URL")
    val coverImageUrl: String,
    @Schema(description = "行程描述")
    val description: String?,
    @Schema(description = "行程亮點", example = """["東京市區飯店","迪士尼樂園","一天自由活動"]""")
    val highlights: List<String>?,
    @Schema(description = "標籤", example = """["親子","日本","東京"]""")
    val tags: List<String>?,
    @Schema(description = "行程圖片列表（用於詳情頁圖片輪播）")
    val images: List<TourImageResponse>
)

@Schema(description = "行程圖片")
data class TourImageResponse(
    @Schema(description = "圖片 URL")
    val imageUrl: String,
    @Schema(description = "圖片替代文字", example = "東京市區景色")
    val altText: String?,
    @Schema(description = "排序", example = "1")
    val sort: Int,
    @Schema(description = "是否為封面圖")
    val isCover: Boolean
)

// ===== Admin Tour (後台用，含全部欄位) =====

@Schema(description = "後台行程資料（含 id 與時間戳）")
data class AdminTourResponse(
    val id: Long,
    val tourCode: String,
    val title: String,
    val subtitle: String?,
    val country: String,
    val city: String?,
    val region: String?,
    val departureDate: String,
    val returnDate: String?,
    val days: Int,
    val nights: Int?,
    val price: BigDecimal,
    val originalPrice: BigDecimal?,
    val seatsTotal: Int,
    val seatsAvailable: Int,
    val status: String,
    val coverImageUrl: String,
    val description: String?,
    val highlights: List<String>?,
    val tags: List<String>?,
    val createdAt: String,
    val updatedAt: String
)
