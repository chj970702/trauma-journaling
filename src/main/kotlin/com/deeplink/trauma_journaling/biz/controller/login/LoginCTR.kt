package com.deeplink.trauma_journaling.biz.controller.login

import com.deeplink.trauma_journaling.biz.service.user.LoginSVC
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class LoginCTR (
    private val loginSVC: LoginSVC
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
}