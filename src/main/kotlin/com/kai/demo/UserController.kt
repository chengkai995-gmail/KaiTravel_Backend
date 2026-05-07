package com.kai.demo

import com.kai.demo.dto.ApiResponse
import com.kai.demo.dto.CreateUserRequest
import com.kai.demo.dto.ForgotPasswordRequest
import com.kai.demo.dto.LoginRequest
import com.kai.demo.dto.LoginResponse
import com.kai.demo.dto.RefreshTokenRequest
import com.kai.demo.dto.ResetPasswordRequest
import com.kai.demo.dto.UserResponse
import com.kai.demo.dto.VerifyCodeRequest
import com.kai.demo.service.UserService
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
class UserController(
    private val userService: UserService
) {

    @PostMapping("/createUser")
    fun createUser(@Valid @RequestBody request: CreateUserRequest): ApiResponse<Nothing> {
        userService.createUser(request)
        return ApiResponse.success("使用者建立成功")
    }

    @PostMapping("/adminLogin")
    fun adminLogin(@Valid @RequestBody request: LoginRequest): ApiResponse<LoginResponse> {
        val response = userService.login(request)
        val role = userService.getRoleByEmail(request.email)
        if (role != "ADMIN") {
            throw com.kai.demo.exception.BusinessException(
                code = "FORBIDDEN_ROLE",
                message = "此帳號不是管理員，無法登入後台"
            )
        }
        return ApiResponse.success("登入成功", response)
    }

    @PostMapping("/appLogin")
    fun appLogin(@Valid @RequestBody request: LoginRequest): ApiResponse<LoginResponse> {
        val response = userService.login(request)
        // App 登入只允許 USER
        val role = userService.getRoleByEmail(request.email)
        if (role != "USER") {
            throw com.kai.demo.exception.BusinessException(
                code = "FORBIDDEN_ROLE",
                message = "此帳號無法登入 App"
            )
        }
        return ApiResponse.success("登入成功", response)
    }

    @PostMapping("/refreshToken")
    fun refreshToken(@Valid @RequestBody request: RefreshTokenRequest): ApiResponse<LoginResponse> =
        ApiResponse.success("Token 已更新", userService.refreshToken(request))

    @PostMapping("/forgotPassword")
    fun forgotPassword(@Valid @RequestBody request: ForgotPasswordRequest): ApiResponse<Nothing> {
        userService.forgotPassword(request)
        return ApiResponse.success("驗證碼已寄出，請查收信箱")
    }

    @PostMapping("/verifyCode")
    fun verifyCode(@Valid @RequestBody request: VerifyCodeRequest): ApiResponse<Nothing> {
        userService.verifyCode(request)
        return ApiResponse.success("驗證碼正確")
    }

    @PostMapping("/resetPassword")
    fun resetPassword(@Valid @RequestBody request: ResetPasswordRequest): ApiResponse<Nothing> {
        userService.resetPassword(request)
        return ApiResponse.success("密碼重設成功")
    }

    @GetMapping("/getUserProfile")
    fun getUserProfile(@RequestAttribute userEmail: String): ApiResponse<UserResponse> =
        ApiResponse.success("查詢成功", userService.getUserProfile(userEmail))
}