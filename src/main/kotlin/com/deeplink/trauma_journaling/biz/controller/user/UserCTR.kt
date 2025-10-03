package com.deeplink.trauma_journaling.biz.controller.user

import com.deeplink.trauma_journaling.biz.dto.request.user.ChangeNotiEmailRequest
import com.deeplink.trauma_journaling.biz.dto.request.user.LocalSignupRequest
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.user.LoginResponse
import com.deeplink.trauma_journaling.biz.service.joinqa.JoinQASVC
import com.deeplink.trauma_journaling.biz.service.user.UserSVC
import com.deeplink.trauma_journaling.common.GraphQLPayload
import com.deeplink.trauma_journaling.biz.toplevel.requireLogin
import jakarta.servlet.http.HttpSession
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.ContextValue
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class UserCTR(
        private val userSVC: UserSVC,
        private val joinQASVC: JoinQASVC
) {
    @GetMapping("/")
    fun home(): String = """
        <a href="/oauth2/authorization/google">구글 로그인</a>
        <a href="/oauth2/authorization/naver">네이버 로그인</a>
        <a href="/oauth2/authorization/kakao">카카오 로그인</a>
    """.trimIndent()

    // 로그인 확인 API
    @GraphQLPayload
    @QueryMapping
    fun isLogin(@ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse {
        return if (userSeq != null)
            BaseResponse(true, "로그인 상태입니다.")
        else
            BaseResponse(false, "로그인되지 않았습니다.")
    }

    // 로컬 회원가입
    @GraphQLPayload
    @MutationMapping
    fun signUpByLocal(@Argument req: LocalSignupRequest,
                      @ContextValue("session") session: HttpSession): LoginResponse {
        val userSeq = userSVC.signUpByLocal(req)
        session.setAttribute("USER_SEQ", userSeq)

        return if (userSeq != null)
            LoginResponse(true, "회원가입이 완료되었습니다.", true, true)
        else
            LoginResponse(false, "회원가입에 실패했습니다.", true, true)
    }

    // 로컬 로그인
    @GraphQLPayload
    @MutationMapping
    fun loginByLocal(@Argument email: String,
                     @Argument password: String,
                     @ContextValue("session") session: HttpSession): LoginResponse {
        val userSeq = userSVC.loginByLocal(email, password)
        session.setAttribute("USER_SEQ", userSeq)
        // TODO 약관동의
        val hasAnswerAllQuestion = joinQASVC.hasAnswerAllQuestion(userSeq)
        return LoginResponse(true, "로그인이 완료되었습니다.", !hasAnswerAllQuestion, false)
    }

    // 알림 받을 이메일 변경
    @GraphQLPayload
    @MutationMapping
    fun changeNotiEmail(@Argument req: ChangeNotiEmailRequest,
                        @ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse {
        val userSeq = requireLogin(userSeq)
        val count   = userSVC.changeNotiEmail(userSeq, req)

        return if (count > 0)
            BaseResponse(true, "이메일 변경이 완료되었습니다.")
        else
            BaseResponse(false, "이메일 변경에 실패했습니다.")
    }

}