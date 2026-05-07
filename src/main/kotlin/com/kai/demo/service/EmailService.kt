package com.kai.demo.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

@Service
class EmailService(
    @Value("\${resend.api-key}") private val apiKey: String,
    @Value("\${resend.from}") private val fromEmail: String
) {

    private val restClient = RestClient.create()

    fun sendVerificationCode(toEmail: String, code: String) {
        val body = mapOf(
            "from" to fromEmail,
            "to" to listOf(toEmail),
            "subject" to "密碼重設驗證碼",
            "text" to "您的驗證碼為：$code\n\n此驗證碼將於 5 分鐘後失效，請盡快使用。"
        )

        restClient.post()
            .uri("https://api.resend.com/emails")
            .header("Authorization", "Bearer $apiKey")
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .retrieve()
            .toBodilessEntity()
    }
}


