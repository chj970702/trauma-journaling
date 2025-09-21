package com.deeplink.trauma_journaling.biz.dto.request.user

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

data class ChangeNotiEmailRequest (
        @field:NotBlank(message = "이메일을 입력해주세요.")
        @field:Email(message = "이메일 형식이 올바르지 않습니다.")
        @field:Pattern(regexp = ".+@.+\\..+", message = "이메일 형식이 올바르지 않습니다.")
        val email: String
)