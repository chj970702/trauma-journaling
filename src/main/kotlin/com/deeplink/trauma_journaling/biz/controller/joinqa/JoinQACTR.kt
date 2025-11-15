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
import org.springframework.stereotype.Controller

@Controller
class JoinQACTR(
        private val joinQASVC: JoinQASVC
) {

    @QueryMapping
    @GraphQLPayload
    fun getJoinQuestion(): BaseResponse<List<QuestionResponse>> {
        return joinQASVC.getJoinQuestion()
    }

    @GraphQLPayload
    @MutationMapping
    fun saveJoinQuestionAnswer(@Argument req: List<AnswerRequest>,
                   @ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<Unit> {
        val userSeq = requireLogin(userSeq)
        return joinQASVC.saveAnswer(userSeq, req)

    }
}