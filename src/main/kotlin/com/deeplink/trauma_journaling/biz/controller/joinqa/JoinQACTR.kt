package com.deeplink.trauma_journaling.biz.controller.joinqa

import com.deeplink.trauma_journaling.biz.dto.request.joinqa.AnswerRequest
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.joinqa.QuestionResponse
import com.deeplink.trauma_journaling.biz.service.joinqa.JoinQASVC
import com.deeplink.trauma_journaling.common.GraphQLPayload
import com.deeplink.trauma_journaling.biz.toplevel.requireLogin
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.ContextValue
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class JoinQACTR(
        private val joinQASVC: JoinQASVC
) {

    @QueryMapping
    fun getJoinQuestion(): List<QuestionResponse> {
        return joinQASVC.getJoinQuestion()
    }

    @GraphQLPayload
    @MutationMapping
    fun saveAnswer(@Argument req: List<AnswerRequest>,
                   @ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse {
        val userSeq = requireLogin(userSeq)
        val result  = joinQASVC.saveAnswer(userSeq, req)

        return if (result > 0)
            BaseResponse(true, "정보입력 저장이 완료되었습니다.")
        else
            BaseResponse(false, "정보입력 저장에 실패했습니다.")
    }
}