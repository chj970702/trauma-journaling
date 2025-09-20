package com.deeplink.trauma_journaling.biz.dto.request.user

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class LocalSignupRequest(
        @field:NotBlank(message = "이메일을 입력해주세요.")
        @field:Email(message = "이메일 형식이 올바르지 않습니다.")
        @field:Pattern(regexp = ".+@.+\\..+", message = "이메일 형식이 올바르지 않습니다.")
        val email: String,
        @field:NotBlank(message = "비밀번호를 입력해주세요.")
        @field:Size(min = 8, max = 32, message = "비밀번호는 8자 이상 32자 이하로 입력해주세요.")
        val password: String,
        @field:NotBlank(message = "비밀번호 확인값을 입력해주세요.")
        @field:Size(min = 8, max = 16, message = "비밀번호 확인은 8자 이상 32자 이하로 입력해주세요.")
        val passwordConfirm: String
)