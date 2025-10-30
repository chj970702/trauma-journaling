package com.deeplink.trauma_journaling.exception.rabbit

class RetryableException (
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)