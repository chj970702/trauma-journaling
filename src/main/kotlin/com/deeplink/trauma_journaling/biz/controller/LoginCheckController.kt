package com.deeplink.trauma_journaling.biz.controller

import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.common.GraphQLPayload
import org.springframework.graphql.data.method.annotation.ContextValue
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class LoginCheckController {
    @GraphQLPayload
    @QueryMapping
    fun isLogin(@ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse {
        return if (userSeq != null)
            BaseResponse(true, "로그인 상태입니다.")
        else
            BaseResponse(false, "로그인되지 않았습니다.")
    }
}