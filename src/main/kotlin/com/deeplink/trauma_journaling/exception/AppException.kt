package com.deeplink.trauma_journaling.exception

import org.springframework.http.HttpStatus

class AppException(
        override val message: String,
        val status: HttpStatus = HttpStatus.BAD_REQUEST
) : RuntimeException(message)