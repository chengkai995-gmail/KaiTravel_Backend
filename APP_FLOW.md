# 旅遊 App 完整 API 流程

> Base URL: `http://localhost:8080`
> null 欄位不會出現在 response 中

---

## 一、註冊

```
POST /api/users/createUser

{
  "name": "王小明",
  "email": "ming@example.com",
  "password": "Test1234",
  "phone": "0912345678",
  "birthday": "1995-06-15",
  "gender": "MALE",
  "city": "台北",
  "marketingConsent": true
}
```

回傳：
```json
{
  "success": true,
  "message": "使用者建立成功"
}
```

---

## 二、App 登入（只允許 USER 角色）

```
POST /api/users/appLogin

{
  "email": "ming@example.com",
  "password": "Test1234"
}
```

回傳：
```json
{
  "success": true,
  "message": "登入成功",
  "data": {
    "token": "eyJhbGci...",
    "refreshToken": "eyJhbGci..."
  }
}
```

> 📌 **拿到 `token` 後，之後所有需要登入的 API 都要在 Header 帶：**
> `Authorization: Bearer eyJhbGci...`

---

## 三、瀏覽首頁（不需要登入）

```
GET /api/home
```

回傳各區塊 + 內容：
```json
{
  "success": true,
  "message": "success",
  "data": {
    "sections": [
      {
        "sectionKey": "main_banner",
        "sectionType": "BANNER",
        "title": "首頁輪播",
        "items": [
          {
            "itemKey": "banner-japan-spring",
            "title": "日本春季賞櫻早鳥",
            "subtitle": "東京、大阪、京都精選行程",
            "label": "早鳥優惠",
            "description": "精選日本賞櫻路線，機位有限，立即搶購！",
            "imageUrl": "https://picsum.photos/seed/travel-landscape-001/1200/800",
            "targetType": "TOUR_LIST",
            "targetQuery": { "country": "日本", "keyword": "賞櫻" },
            "sort": 1,
            "highRecommend": true,
            "isNew": true
          }
        ]
      },
      {
        "sectionKey": "popular_tours",
        "sectionType": "TOUR_RECOMMEND",
        "title": "熱門行程推薦",
        "subtitle": "精選高人氣旅遊商品",
        "items": [...]
      },
      {
        "sectionKey": "flash_sale",
        "sectionType": "FLASH_SALE",
        "title": "限時促銷",
        "items": [
          {
            "title": "沖繩海島四日",
            "price": 38000,
            "discountPrice": 28500,
            "label": "限時75折"
          }
        ]
      }
    ]
  }
}
```

### App 怎麼用？
| sectionType | 畫面 | 點擊行為 |
|---|---|---|
| `BANNER` | 全寬輪播 | 看 `targetType` |
| `TOUR_RECOMMEND` | 橫向滑動卡片 | 看 `targetType` |
| `CAMPAIGN` | 主題專區（日本/歐洲） | 看 `targetType` |
| `FLASH_SALE` | 倒數優惠卡片 | 看 `targetType` |

### targetType 點擊邏輯
| targetType | 做什麼 |
|---|---|
| `TOUR_DETAIL` | 用 `targetTourId` 去打 `/api/tours/{tourCode}` |
| `TOUR_LIST` | 跳搜尋頁，帶入 `targetQuery` 的條件 |
| `WEB_URL` | 開 WebView，網址是 `targetUrl` |
| `NONE` | 純展示不跳轉 |

---

## 四、搜尋行程（不需要登入）

```
GET /api/tours?keyword=東京&country=日本&minPrice=30000&maxPrice=50000&page=1&pageSize=20
```

所有參數都是可選的：
| 參數 | 說明 |
|---|---|
| `keyword` | 關鍵字（搜標題、城市） |
| `country` | 國家 |
| `minPrice` | 最低價 |
| `maxPrice` | 最高價 |
| `page` | 頁碼（從 1 開始） |
| `pageSize` | 每頁筆數（預設 20） |

回傳：
```json
{
  "success": true,
  "data": {
    "items": [
      {
        "tourId": 1,
        "tourCode": "JP-TYO-001",
        "title": "東京迪士尼親子五日",
        "country": "日本",
        "city": "東京",
        "departureDate": "2026-06-21",
        "days": 5,
        "price": 39900,
        "originalPrice": 45900,
        "seatsAvailable": 12,
        "status": "AVAILABLE",
        "coverImageUrl": "https://picsum.photos/seed/travel-landscape-001/1200/800"
      }
    ],
    "page": 1,
    "pageSize": 20,
    "totalCount": 8,
    "hasNextPage": false
  }
}
```

---

## 五、行程詳情（不需要登入）

```
GET /api/tours/JP-TYO-001
```

回傳完整資料 + 圖片輪播：
```json
{
  "success": true,
  "data": {
    "tourId": 1,
    "tourCode": "JP-TYO-001",
    "title": "東京迪士尼親子五日",
    "subtitle": "暢遊東京市區與迪士尼",
    "country": "日本",
    "city": "東京",
    "region": "關東",
    "departureDate": "2026-06-21",
    "returnDate": "2026-06-25",
    "days": 5,
    "nights": 4,
    "price": 39900,
    "originalPrice": 45900,
    "seatsTotal": 30,
    "seatsAvailable": 12,
    "status": "AVAILABLE",
    "coverImageUrl": "https://...",
    "description": "適合親子旅遊...",
    "highlights": ["東京市區飯店", "迪士尼樂園", "一天自由活動"],
    "tags": ["親子", "日本", "東京", "迪士尼"],
    "images": [
      { "id": 1, "imageUrl": "https://...", "altText": "東京行程主圖", "sort": 1, "isCover": true },
      { "id": 2, "imageUrl": "https://...", "altText": "東京市區景色", "sort": 2, "isCover": false },
      { "id": 3, "imageUrl": "https://...", "altText": "迪士尼樂園", "sort": 3, "isCover": false }
    ]
  }
}
```

---

## 六、查看個人資料（需要登入）

```
GET /api/users/getUserProfile
Header: Authorization: Bearer {token}
```

---

## 七、Token 過期 → 換新 Token

```
POST /api/users/refreshToken

{
  "refreshToken": "eyJhbGci..."
}
```

回傳新的 token + refreshToken。

---

## 八、忘記密碼流程（3 步驟）

### Step 1：發送驗證碼
```
POST /api/users/forgotPassword
{ "email": "ming@example.com" }
```

### Step 2：驗證驗證碼
```
POST /api/users/verifyCode
{ "email": "ming@example.com", "code": "123456" }
```

### Step 3：重設密碼
```
POST /api/users/resetPassword
{ "email": "ming@example.com", "newPassword": "NewPass5678" }
```

---

## 完整 App 畫面對應

| App 畫面 | 打哪支 API | 時機 |
|---|---|---|
| 註冊頁 | `POST /api/users/createUser` | 新用戶 |
| 登入頁 | `POST /api/users/appLogin` | 開 App |
| 首頁 | `GET /api/home` | 登入後首頁 |
| 搜尋/列表頁 | `GET /api/tours?...` | 點搜尋或 Banner |
| 行程詳情頁 | `GET /api/tours/{tourCode}` | 點卡片 |
| 個人資料頁 | `GET /api/users/getUserProfile` | 點個人 |
| 忘記密碼 | 3 支 API 依序打 | 登入頁連結 |

---

## ⚠️ 目前還沒有的功能（未來擴充）
- 收藏行程（加入最愛）
- 下單 / 報名
- 付款
- 訂單查詢
- 評價 / 評論

