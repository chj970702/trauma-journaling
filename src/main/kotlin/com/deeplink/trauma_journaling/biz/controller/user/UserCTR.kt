package com.deeplink.trauma_journaling.biz.controller.user

import com.deeplink.trauma_journaling.biz.dto.request.user.ChangeEmailRequest
import com.deeplink.trauma_journaling.biz.dto.request.user.LocalLoginRequest
import com.deeplink.trauma_journaling.biz.dto.request.user.LocalSignupRequest
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.service.user.UserSVC
import com.deeplink.trauma_journaling.common.GraphQLPayload
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class UserCTR(
        private val userSVC: UserSVC
) {
    @GetMapping("/")
    fun home(): String = """
        <a href="/oauth2/authorization/google">구글 로그인</a>
        <a href="/oauth2/authorization/naver">네이버 로그인</a>
        <a href="/oauth2/authorization/kakao">카카오 로그인</a>
    """.trimIndent()

    // 로컬 회원가입
    @GraphQLPayload
    @MutationMapping
    fun signUpByLocal(@Argument req: LocalSignupRequest): BaseResponse {
        val count = userSVC.signUpByLocal(req)

        return if (count > 0)
            BaseResponse(true, "회원가입이 완료되었습니다.")
        else
            BaseResponse(false, "회원가입에 실패했습니다.")
    }

    // 로컬 로그인
    @GraphQLPayload
    @MutationMapping
    fun loginByLocal(@Argument req: LocalLoginRequest): BaseResponse {
        userSVC.loginByLocal(req)

        return BaseResponse(true, "로그인이 완료되었습니다.")
    }

    // 이메일 변경
    @GraphQLPayload
    @MutationMapping
    fun changeEmail(@Argument req: ChangeEmailRequest): BaseResponse {
        val count = userSVC.changeEmail(req)

        return if (count > 0)
            BaseResponse(true, "이메일 변경이 완료되었습니다.")
        else
            BaseResponse(false, "이메일 변경에 실패했습니다.")
    }

}