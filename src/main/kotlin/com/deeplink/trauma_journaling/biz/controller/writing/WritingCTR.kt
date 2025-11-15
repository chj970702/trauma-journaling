package com.deeplink.trauma_journaling.biz.controller.writing

import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.writing.WritingResponse
import com.deeplink.trauma_journaling.biz.service.writing.WritingSVC
import com.deeplink.trauma_journaling.common.GraphQLPayload
import com.deeplink.trauma_journaling.biz.toplevel.requireLogin
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.ContextValue
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.stereotype.Controller

@Controller
class WritingCTR(
        private val writingSVC: WritingSVC
) {
    @GraphQLPayload
    @MutationMapping
    fun applyWriting(@Argument topicSeq: Int,
                     @ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<Unit> {
        val userSeq = requireLogin(userSeq)

        return writingSVC.applyWriting(topicSeq, userSeq)
    }

    @GraphQLPayload
    @MutationMapping
    fun saveWriting(@Argument content: String,
                    @Argument topicSeq: Int,
                    @ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<Unit> {
        val userSeq = requireLogin(userSeq)
        return writingSVC.insertWriting(content, userSeq, topicSeq)
    }

    @QueryMapping
    fun getWritingParticipation(@ContextValue("userSeq", required = false) userSeq: Int?): List<WritingResponse> {
        val userSeq = requireLogin(userSeq)

        return writingSVC.getWritingParticipation(userSeq)
    }
}