package com.kai.demo.exception

class BusinessException(
    val code: String,
    override val message: String
) : RuntimeException(message)