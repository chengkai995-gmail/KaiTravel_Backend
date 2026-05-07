package com.kai.demo.service

import com.kai.demo.config.PasswordEncoder
import com.kai.demo.dto.CreateUserRequest
import com.kai.demo.dto.ForgotPasswordRequest
import com.kai.demo.dto.LoginRequest
import com.kai.demo.dto.LoginResponse
import com.kai.demo.dto.RefreshTokenRequest
import com.kai.demo.dto.ResetPasswordRequest
import com.kai.demo.dto.UserResponse
import com.kai.demo.dto.VerifyCodeRequest
import com.kai.demo.entity.Gender
import com.kai.demo.entity.RoleType
import com.kai.demo.entity.UserProfileEntity
import com.kai.demo.exception.BusinessException
import com.kai.demo.repository.UserRepository
import com.kai.demo.security.JwtUtil
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.LocalDateTime

@Service
class UserService(
    private val userRepository: UserRepository,
    private val jwtUtil: JwtUtil,
    private val emailService: EmailService,
    private val verificationCodeStore: VerificationCodeStore,
    private val passwordEncoder: PasswordEncoder
) {

    fun createUser(request: CreateUserRequest) {
        if (userRepository.existsByName(request.name)) {
            throw BusinessException(code = "NAME_ALREADY_EXISTS", message = "名稱 ${request.name} 已存在")
        }
        if (userRepository.existsByEmail(request.email)) {
            throw BusinessException(code = "EMAIL_ALREADY_EXISTS", message = "Email ${request.email} 已存在")
        }

        userRepository.save(
            UserProfileEntity(
                roleType = RoleType.USER,
                name = request.name,
                email = request.email,
                passwordHash = passwordEncoder.encode(request.password),
                phone = request.phone,
                birthday = request.birthday?.let { LocalDate.parse(it) },
                gender = request.gender?.let { Gender.valueOf(it.uppercase()) },
                address = request.address,
                city = request.city,
                postCode = request.postCode,
                marketingConsent = request.marketingConsent
            )
        )
    }

    fun login(request: LoginRequest): LoginResponse {
        val user = userRepository.findByEmail(request.email)
            ?: throw BusinessException(code = "USER_NOT_FOUND", message = "找不到使用者: ${request.email}")

        if (!passwordEncoder.matches(request.password, user.passwordHash)) {
            throw BusinessException(code = "INVALID_PASSWORD", message = "密碼錯誤")
        }

        user.lastLoginAt = LocalDateTime.now()
        userRepository.save(user)

        val token = jwtUtil.generateToken(user.email, user.roleType.name)
        val refreshToken = jwtUtil.generateRefreshToken(user.email)
        return LoginResponse(token = token, refreshToken = refreshToken)
    }

    fun refreshToken(request: RefreshTokenRequest): LoginResponse {
        if (!jwtUtil.validateToken(request.refreshToken)) {
            throw BusinessException(code = "INVALID_REFRESH_TOKEN", message = "Refresh token 無效或已過期")
        }
        if (!jwtUtil.isRefreshToken(request.refreshToken)) {
            throw BusinessException(code = "INVALID_REFRESH_TOKEN", message = "這不是 refresh token")
        }
        val email = jwtUtil.getEmailFromToken(request.refreshToken)
        val user = userRepository.findByEmail(email)
            ?: throw BusinessException(code = "USER_NOT_FOUND", message = "找不到使用者: $email")

        val newToken = jwtUtil.generateToken(user.email, user.roleType.name)
        val newRefreshToken = jwtUtil.generateRefreshToken(user.email)
        return LoginResponse(token = newToken, refreshToken = newRefreshToken)
    }

    fun forgotPassword(request: ForgotPasswordRequest) {
        userRepository.findByEmail(request.email)
            ?: throw BusinessException(code = "USER_NOT_FOUND", message = "找不到使用者: ${request.email}")

        val code = (100000..999999).random().toString()
        verificationCodeStore.save(request.email, code)
        emailService.sendVerificationCode(request.email, code)
    }

    fun verifyCode(request: VerifyCodeRequest) {
        if (!verificationCodeStore.verify(request.email, request.code)) {
            throw BusinessException(code = "INVALID_CODE", message = "驗證碼錯誤或已過期")
        }
    }

    fun resetPassword(request: ResetPasswordRequest) {
        if (!verificationCodeStore.isVerified(request.email)) {
            throw BusinessException(code = "NOT_VERIFIED", message = "請先驗證驗證碼")
        }
        val user = userRepository.findByEmail(request.email)
            ?: throw BusinessException(code = "USER_NOT_FOUND", message = "找不到使用者: ${request.email}")

        user.passwordHash = passwordEncoder.encode(request.newPassword)
        user.lastPasswordChangedAt = LocalDateTime.now()
        user.updatedAt = LocalDateTime.now()
        userRepository.save(user)
    }

    fun getUserProfile(email: String): UserResponse {
        val entity = userRepository.findByEmail(email)
            ?: throw BusinessException(code = "USER_NOT_FOUND", message = "找不到使用者: $email")
        return entity.toResponse()
    }

    fun updateRole(email: String, newRoleType: String) {
        val roleType = try {
            RoleType.valueOf(newRoleType.uppercase())
        } catch (e: IllegalArgumentException) {
            throw BusinessException(code = "INVALID_ROLE_TYPE", message = "Invalid role type: $newRoleType")
        }
        val user = userRepository.findByEmail(email)
            ?: throw BusinessException(code = "USER_NOT_FOUND", message = "找不到使用者: $email")
        user.roleType = roleType
        user.updatedAt = LocalDateTime.now()
        userRepository.save(user)
    }

    fun findAll(): List<UserResponse> =
        userRepository.findAll().map { it.toResponse() }

    fun getRoleByEmail(email: String): String {
        val user = userRepository.findByEmail(email)
            ?: throw BusinessException(code = "USER_NOT_FOUND", message = "找不到使用者: $email")
        return user.roleType.name
    }

    private fun UserProfileEntity.toResponse() = UserResponse(
        roleType = roleType.name,
        status = status.name,
        name = name,
        email = email,
        emailVerified = emailVerified,
        phone = phone,
        birthday = birthday?.toString(),
        gender = gender?.name,
        address = address,
        city = city,
        postCode = postCode,
        marketingConsent = marketingConsent,
        lastLoginAt = lastLoginAt?.toString(),
        createdAt = createdAt.toString()
    )
}