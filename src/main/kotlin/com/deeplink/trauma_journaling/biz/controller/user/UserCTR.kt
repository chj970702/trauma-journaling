package com.deeplink.trauma_journaling.biz.controller.user

import com.deeplink.trauma_journaling.biz.dto.request.ChangeEmailRequest
import com.deeplink.trauma_journaling.biz.dto.request.SignUpRequest
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.service.user.UserSVC
import com.deeplink.trauma_journaling.common.GraphQLPayload
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class UserCTR(
        private val userSVC: UserSVC
) {
    // 클라이언트가 현재 사용자의 정보 조회
    // TODO: 위치 이동 필요?
    @GetMapping("/me")
    fun me(@AuthenticationPrincipal user: OAuth2User?): Map<String, Any?> {
        requireNotNull(user) { "unAuthenticated" }
        return user.attributes
    }

    @GetMapping("/")
    fun home(): String = """
        <a href="/oauth2/authorization/google">구글 로그인</a>
        <a href="/oauth2/authorization/naver">네이버 로그인</a>
        <a href="/oauth2/authorization/kakao">카카오 로그인</a>
    """.trimIndent()

    // 로컬 회원가입
    @GraphQLPayload
    @MutationMapping
    fun signUp(@Argument input: SignUpRequest): BaseResponse {
        val count = userSVC.registerByLocal(input)

        return if (count > 0)
            BaseResponse(true, "회원가입이 완료되었습니다.")
        else
            BaseResponse(false, "회원가입에 실패했습니다.")
    }

    // 이메일 변경
    @GraphQLPayload
    @MutationMapping
    fun changeEmail(@Argument input: ChangeEmailRequest): BaseResponse {
        val count = userSVC.changeEmail(input)

        return if (count > 0)
            BaseResponse(true, "이메일 변경이 완료되었습니다.")
        else
            BaseResponse(false, "이메일 변경에 실패했습니다.")
    }

}