package com.kai.demo.service

import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

@Component
class VerificationCodeStore {

    private data class CodeEntry(val code: String, val expireAt: Long, val verified: Boolean = false)

    private val store = ConcurrentHashMap<String, CodeEntry>()

    fun save(email: String, code: String) {
        val expireAt = System.currentTimeMillis() + 5 * 60 * 1000 // 5 分鐘
        store[email] = CodeEntry(code, expireAt)
    }

    /** 驗證驗證碼，通過後標記為已驗證（不刪除，留給 resetPassword 用） */
    fun verify(email: String, code: String): Boolean {
        val entry = store[email] ?: return false
        if (System.currentTimeMillis() > entry.expireAt) {
            store.remove(email)
            return false
        }
        if (entry.code != code) return false
        // 標記已驗證，給 5 分鐘時間去改密碼
        store[email] = entry.copy(verified = true, expireAt = System.currentTimeMillis() + 5 * 60 * 1000)
        return true
    }

    /** 確認該 email 是否已通過驗證碼驗證 */
    fun isVerified(email: String): Boolean {
        val entry = store[email] ?: return false
        if (System.currentTimeMillis() > entry.expireAt) {
            store.remove(email)
            return false
        }
        if (!entry.verified) return false
        store.remove(email) // 用完即刪
        return true
    }
}

