package com.deeplink.trauma_journaling.biz.controller.writing

import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.service.writing.WritingSVC
import com.deeplink.trauma_journaling.common.GraphQLPayload
import com.deeplink.trauma_journaling.common.requireLogin
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.ContextValue
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class WritingController(
        private val writingSVC: WritingSVC
) {
    @GraphQLPayload
    @MutationMapping
    fun applyWriting(@Argument topicSeq: Int,
                     @ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse {
        val userSeq = requireLogin(userSeq)
        val result  = writingSVC.applyWriting(topicSeq, userSeq)

        return if (result > 0)
            BaseResponse(true, "글쓰기 신청이 완료됬습니다.")
        else
            BaseResponse(false, "글쓰기 신청에 실패했습니다.")
    }
}