package com.deeplink.trauma_journaling.biz.controller.user

import com.deeplink.trauma_journaling.biz.dto.request.terms.TermsRequest
import com.deeplink.trauma_journaling.biz.dto.request.user.ChangeNotiEmailRequest
import com.deeplink.trauma_journaling.biz.dto.request.user.LocalSignupRequest
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.terms.TermsResponse
import com.deeplink.trauma_journaling.biz.dto.response.user.LoginResponse
import com.deeplink.trauma_journaling.biz.service.joinqa.JoinQASVC
import com.deeplink.trauma_journaling.biz.service.user.UserSVC
import com.deeplink.trauma_journaling.biz.toplevel.requireLogin
import com.deeplink.trauma_journaling.common.GraphQLPayload
import jakarta.servlet.http.HttpSession
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.ContextValue
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.stereotype.Controller

@Controller
class UserCTR(
        private val userSVC: UserSVC,
        private val joinQASVC: JoinQASVC
) {
    // 로그인 확인
    @GraphQLPayload
    @QueryMapping
    fun isLogin(@ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<Unit> {
        return if (userSeq != null)
            BaseResponse(true, "로그인 상태입니다.")
        else
            BaseResponse(false, "로그인되지 않았습니다.")
    }

    // 로컬 회원가입
    @GraphQLPayload
    @MutationMapping
    fun signUpByLocal(@Argument req: LocalSignupRequest,
                      @ContextValue("session") session: HttpSession): BaseResponse<LoginResponse> {
        return  userSVC.signUpByLocal(req, session)
    }

    // 로컬 로그인
    @GraphQLPayload
    @MutationMapping
    fun loginByLocal(@Argument email: String,
                     @Argument password: String,
                     @ContextValue("session") session: HttpSession): BaseResponse<LoginResponse> {
        return userSVC.loginByLocal(email, password, session)
    }

    // 알림 받을 이메일 변경
    @GraphQLPayload
    @MutationMapping
    fun changeNotiEmail(@Argument req: ChangeNotiEmailRequest,
                        @ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<Unit> {
        val userSeq = requireLogin(userSeq)

        return userSVC.changeNotiEmail(userSeq, req)
    }

    @GraphQLPayload
    @MutationMapping
    fun saveTerms(@Argument req: List<TermsRequest>,
                  @ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<Unit> {
        val userSeq = requireLogin(userSeq)

        return userSVC.saveTerms(req, userSeq)
    }

    @GraphQLPayload
    @QueryMapping
    fun getTerms(@ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<List<TermsResponse>> {
        requireLogin(userSeq)

        return userSVC.getTerms()
    }

}