package com.deeplink.trauma_journaling.exception.rabbit

class NonRetryableException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)