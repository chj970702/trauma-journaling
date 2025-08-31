package com.deeplink.trauma_journaling.biz.controller.login

import com.deeplink.trauma_journaling.biz.service.user.LoginSVC
import com.deeplink.trauma_journaling.biz.service.user.UserSVC
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

data class SignUpRequest(
        @field:NotBlank(message = "이메일을 입력해주세요.")
        @field: Email(message = "이메일 형식이 올바르지 않습니다.")
        @field:Pattern(regexp = ".+@.+\\..+", message = "이메일 형식이 올바르지 않습니다.")
        val email: String,
        @field:NotBlank(message = "비밀번호를 입력해주세요.")
        @field:Size(min = 8, max = 16, message = "비밀번호는 8~16자여야 합니다.")
        val password: String,
        @field:NotBlank(message = "비밀번호 확인값을 입력해주세요.")
        @field:Size(min = 8, max = 16, message = "비밀번호 확인은 8~16자여야 합니다.")
        val passwordConfirm: String
)
data class SignupResponse(
        val success: Boolean,
        val message: String
)

@RestController
class LoginCTR (
    private val loginSVC: LoginSVC,
    private val userSVC: UserSVC
)
{
    // 클라이언트가 현재 사용자의 정보를 조회하는 API
    // TODO: 위치 이동 필요?
    @GetMapping("/me")
    fun me(@AuthenticationPrincipal user: OAuth2User?): Map<String, Any?> {
        requireNotNull(user) {"unAuthenticated"}
        return user.attributes
    }

    @GetMapping("/")
    fun home(): String = """
        <a href="/oauth2/authorization/google">구글 로그인</a>
        <a href="/oauth2/authorization/naver">네이버 로그인</a>
        <a href="/oauth2/authorization/kakao">카카오 로그인</a>
    """.trimIndent()

    @PostMapping("/sign-up")
    fun signup(@Valid @RequestBody req: SignUpRequest): SignupResponse {
        userSVC.register(req)
        return SignupResponse(true, "회원가입이 완료되었습니다.")
    }
}