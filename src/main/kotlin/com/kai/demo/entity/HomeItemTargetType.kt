package com.kai.demo.entity

enum class HomeItemTargetType {
    WEB_URL,      // 開啟外部網頁（WebView），對應欄位：targetUrl
    TOUR_DETAIL,  // 跳轉行程詳情頁，對應欄位：targetTourId
    TOUR_LIST,    // 跳轉行程搜尋列表，對應欄位：targetQuery（JSON 搜尋條件）
    NONE          // 純展示，不跳轉
}
