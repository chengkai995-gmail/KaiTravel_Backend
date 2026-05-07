# 訂單 API 測試流程

## 前置：先登入取得 Token

```bash
POST http://localhost:8080/api/users/appLogin
Content-Type: application/json

{
  "email": "your@email.com",
  "password": "yourpassword"
}
```

回傳的 `token` 之後每個請求都要帶在 Header：
```
Authorization: Bearer <token>
```

---

## Step 1️⃣ 查看可預訂的行程（取得 tourId）

```bash
GET http://localhost:8080/api/tours?page=1&pageSize=5
```

---

## Step 2️⃣ 建立訂單

```bash
POST http://localhost:8080/api/orders
Authorization: Bearer <token>
Content-Type: application/json

{
  "tourCode": "JP-TYO-001",
  "quantity": 2,
  "idempotencyKey": "uuid-random-string-12345"
}
```

> ⚠️ `idempotencyKey` 每次下單要用不同的 UUID，重複的會直接回傳之前的訂單（防重複下單）

---

## Step 3️⃣ 查詢我的訂單

```bash
GET http://localhost:8080/api/orders?page=1&pageSize=10
Authorization: Bearer <token>
```

---

## Step 4️⃣ 查詢單一訂單詳情

```bash
GET http://localhost:8080/api/orders/{orderNo}
Authorization: Bearer <token>
```

---

## Step 5️⃣ 模擬付款成功（金流回呼）

```bash
POST http://localhost:8080/api/orders/payment/callback
Content-Type: application/json

{
  "orderNo": "ORD20260507150530A1B2C3D4",
  "paymentId": "PAY_123456789",
  "success": true
}
```

> 這個 endpoint 不需要 token（模擬金流 server-to-server 回呼）

---

## Step 6️⃣ 模擬付款失敗

```bash
POST http://localhost:8080/api/orders/payment/callback
Content-Type: application/json

{
  "orderNo": "ORD20260507150530A1B2C3D4",
  "paymentId": "PAY_FAILED_001",
  "success": false,
  "failReason": "餘額不足"
}
```

---

## Step 7️⃣ 取消訂單（只有 PENDING 可取消）

```bash
POST http://localhost:8080/api/orders/{orderNo}/cancel
Authorization: Bearer <token>
Content-Type: application/json

{
  "reason": "改變行程計畫"
}
```

---

## Step 8️⃣ 申請退款（只有 PAID 可退）

```bash
POST http://localhost:8080/api/orders/{orderNo}/refund
Authorization: Bearer <token>
```

---

## 測試情境

| 情境 | 步驟 |
|------|------|
| 正常購買 | 登入 → 建立訂單 → 付款成功 |
| 取消訂單 | 登入 → 建立訂單 → 取消 |
| 重複下單 | 同一個 idempotencyKey 打兩次，第二次應回傳相同訂單 |
| 逾期未付 | 建立訂單 → 等 30 分鐘 → 系統自動取消 |
| 付款失敗 | 建立訂單 → 付款回呼 success=false |
| 退款 | 建立訂單 → 付款成功 → 申請退款 |
| 超賣保護 | 席位只剩 1 位時，下 quantity=2 應回傳錯誤 |

---

## 狀態流轉圖

```
PENDING ──→ PAID ──→ REFUNDED
   │
   ├──→ CANCELLED（用戶取消）
   ├──→ EXPIRED（逾期未付）
   └──→ FAILED（付款失敗）
```

