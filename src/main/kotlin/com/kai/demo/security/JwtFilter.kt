package com.kai.demo.security

import com.kai.demo.dto.ApiResponse
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtFilter(
    private val jwtUtil: JwtUtil
) : OncePerRequestFilter() {

    private val publicPaths = listOf(
        "/api/users/createUser",
        "/api/users/adminLogin",
        "/api/users/appLogin",
        "/api/users/refreshToken",
        "/api/users/forgotPassword",
        "/api/users/verifyCode",
        "/api/users/resetPassword",
        "/api/home",
        "/swagger-ui",
        "/v3/api-docs",
        "/api/tours",
        "/api/orders/payment/callback"
    )

    override fun shouldNotFilter(request: HttpServletRequest): Boolean =
        request.method == "OPTIONS" || publicPaths.any { request.requestURI.startsWith(it) }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authHeader = request.getHeader("Authorization")

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            writeError(response, "缺少 Authorization header", "MISSING_TOKEN")
            return
        }

        val token = authHeader.substring(7)

        if (!jwtUtil.validateToken(token)) {
            writeError(response, "Token 無效或已過期", "INVALID_TOKEN")
            return
        }

        request.setAttribute("userEmail", jwtUtil.getEmailFromToken(token))
        request.setAttribute("userRole", jwtUtil.getRoleFromToken(token))

        // /api/admin/** 一律要 ADMIN 角色
        if (request.requestURI.startsWith("/api/admin")) {
            val role = jwtUtil.getRoleFromToken(token)
            if (role != "ADMIN") {
                writeError(response, "需要管理員權限", "FORBIDDEN", HttpServletResponse.SC_FORBIDDEN)
                return
            }
        }

        filterChain.doFilter(request, response)
    }

    private fun writeError(response: HttpServletResponse, message: String, errorCode: String, status: Int = HttpServletResponse.SC_UNAUTHORIZED) {
        response.status = status
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.characterEncoding = "UTF-8"
        val json = """{"success":false,"message":"$message","errorCode":"$errorCode","data":null}"""
        response.writer.write(json)
    }
}


