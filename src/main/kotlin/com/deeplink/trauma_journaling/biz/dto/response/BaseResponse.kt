package com.deeplink.trauma_journaling.biz.dto.response

data class BaseResponse<T>(
        val result: Boolean,
        val message: String? = null,
        val data: T? = null
)