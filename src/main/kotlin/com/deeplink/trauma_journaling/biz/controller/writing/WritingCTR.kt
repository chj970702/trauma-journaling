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
        val result  = writingSVC.applyWriting(topicSeq, userSeq)

        return if (result > 0)
            BaseResponse(true, "글쓰기 신청이 완료되었습니다.")
        else
            BaseResponse(false, "글쓰기 신청에 실패했습니다.")
    }

    @GraphQLPayload
    @MutationMapping
    fun saveWriting(@Argument content: String,
                    @Argument topicSeq: Int,
                    @ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<Unit> {
        val userSeq = requireLogin(userSeq)
        val result  = writingSVC.insertWriting(content, userSeq, topicSeq)

        return if (result > 0)
            BaseResponse(true, "글쓰기가 완료되었습니다.")
        else
            BaseResponse(false, "글쓰기에 실패했습니다.")
    }

    @QueryMapping
    fun getWritingParticipation(@ContextValue("userSeq", required = false) userSeq: Int?): List<WritingResponse> {
        val userSeq = requireLogin(userSeq)

        return writingSVC.getWritingParticipation(userSeq)
    }
}