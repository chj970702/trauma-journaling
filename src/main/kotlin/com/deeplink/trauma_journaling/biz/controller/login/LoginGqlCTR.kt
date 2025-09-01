package com.deeplink.trauma_journaling.biz.controller.login

import com.deeplink.trauma_journaling.biz.service.user.UserSVC
import com.deeplink.trauma_journaling.common.GraphQLPayload
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.stereotype.Controller

@Controller
class LoginGqlCTR(
    private val userSVC: UserSVC
)
{
    @GraphQLPayload
    @MutationMapping
    fun signUp(@Argument input: SignUpRequest): SignupResponse {
        userSVC.register(input)
        return SignupResponse(true, "회원가입이 완료되었습니다.")
    }
}