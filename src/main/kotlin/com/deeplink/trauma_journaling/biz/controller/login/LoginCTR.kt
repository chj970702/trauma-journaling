package com.deeplink.trauma_journaling.biz.controller.login

import com.deeplink.trauma_journaling.biz.service.login.LoginSVC
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class LoginCTR (
    private val loginSVC: LoginSVC
)
{
    @GetMapping("/me")
    fun me(@AuthenticationPrincipal user: OidcUser?): Map<String, Any?> {
        requireNotNull(user) {"unauthenticated"}
        return mapOf(
            "sub" to user.subject,
            "email" to user.email,
            "name" to user.fullName,
            "picture" to user.picture
        )
    }
    @GetMapping("/")
    fun home(): String = """
        <a href="/oauth2/authorization/google">Login with Google</a>
    """.trimIndent()
}