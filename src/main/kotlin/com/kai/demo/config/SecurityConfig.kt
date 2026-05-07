package com.kai.demo.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.security.MessageDigest
import java.util.Base64

@Configuration
class SecurityConfig {

    @Bean
    fun passwordEncoder(): PasswordEncoder = PasswordEncoder()
}

class PasswordEncoder {
    fun encode(rawPassword: String): String {
        // Simple SHA-256 hash (for production use BCrypt with spring-security dependency)
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(rawPassword.toByteArray())
        return Base64.getEncoder().encodeToString(hash)
    }

    fun matches(rawPassword: String, encodedPassword: String): Boolean {
        return encode(rawPassword) == encodedPassword
    }
}
