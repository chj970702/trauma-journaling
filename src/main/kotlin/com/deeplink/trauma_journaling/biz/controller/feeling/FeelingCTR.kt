package com.deeplink.trauma_journaling.biz.controller.feeling

import com.deeplink.trauma_journaling.biz.dto.request.feeling.FeelingAnswerRequest
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.feeling.FeelingQuestionResponse
import com.deeplink.trauma_journaling.biz.service.feeling.FeelingSVC
import com.deeplink.trauma_journaling.biz.toplevel.requireLogin
import com.deeplink.trauma_journaling.common.GraphQLPayload
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.ContextValue
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.stereotype.Controller

@Controller
class FeelingCTR(
        private val feelingSVC: FeelingSVC
) {

    @QueryMapping
    fun getFeelingQuestion(): List<FeelingQuestionResponse> {
        return feelingSVC.getFeelingQuestion()
    }

    @GraphQLPayload
    @MutationMapping
    fun saveFeelingAnswer(@Argument req: List<FeelingAnswerRequest>,
                          @ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<Unit> {
        val userSeq = requireLogin(userSeq)
        val result  = feelingSVC.saveFeelingAnswer(userSeq, req)

        return if (result > 0)
            BaseResponse(true, "마음기록 저장이 완료되었습니다.")
        else
            BaseResponse(false, "마음기록 저장에 실패했습니다.")
    }

    @QueryMapping
    fun hasAnswerAllQuestion(@Argument topicSeq:Int,
                             @ContextValue("userSeq", required = false) userSeq:Int?): BaseResponse<Unit> {
        val userSeq = requireLogin(userSeq)
        val result  = feelingSVC.hasAnswerAllQuestion(userSeq, topicSeq)

        return BaseResponse(result, null)
    }
}