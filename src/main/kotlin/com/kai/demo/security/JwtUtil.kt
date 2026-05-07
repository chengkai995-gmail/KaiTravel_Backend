package com.kai.demo.security

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.Date
import javax.crypto.SecretKey

@Component
class JwtUtil(
    @Value("\${jwt.secret}") private val secret: String,
    @Value("\${jwt.expiration}") private val expiration: Long,
    @Value("\${jwt.refresh-expiration}") private val refreshExpiration: Long
) {

    private val key: SecretKey by lazy {
        Keys.hmacShaKeyFor(secret.toByteArray())
    }

    fun generateToken(email: String, roleType: String): String {
        val now = Date()
        return Jwts.builder()
            .subject(email)
            .claim("role", roleType)
            .claim("type", "access")
            .issuedAt(now)
            .expiration(Date(now.time + expiration))
            .signWith(key)
            .compact()
    }

    fun generateRefreshToken(email: String): String {
        val now = Date()
        return Jwts.builder()
            .subject(email)
            .claim("type", "refresh")
            .issuedAt(now)
            .expiration(Date(now.time + refreshExpiration))
            .signWith(key)
            .compact()
    }

    fun getEmailFromToken(token: String): String =
        getClaims(token).subject

    fun getRoleFromToken(token: String): String =
        getClaims(token)["role"] as String

    fun isRefreshToken(token: String): Boolean =
        getClaims(token)["type"] == "refresh"

    fun validateToken(token: String): Boolean {
        return try {
            getClaims(token)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun getClaims(token: String) =
        Jwts.parser().verifyWith(key).build()
            .parseSignedClaims(token).payload
}

