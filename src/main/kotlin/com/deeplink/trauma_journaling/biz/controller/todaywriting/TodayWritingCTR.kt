package com.deeplink.trauma_journaling.biz.controller.todaywriting

import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.todaywriting.TodayWritingDTO
import com.deeplink.trauma_journaling.biz.dto.response.todaywriting.TodayWritingLikeResponse
import com.deeplink.trauma_journaling.biz.dto.response.todaywriting.TodayWritingResponse
import com.deeplink.trauma_journaling.biz.service.todaywriting.TodayWritingSVC
import com.deeplink.trauma_journaling.biz.toplevel.requireLogin
import com.deeplink.trauma_journaling.common.GraphQLPayload
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.ContextValue
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.stereotype.Controller

/**
 *  오늘의 글 페이지 API
 */
@Controller
class TodayWritingCTR(
    private val todayWritingSVC: TodayWritingSVC
) {
    @QueryMapping
    fun getTodayWritingList(): BaseResponse<TodayWritingResponse> {
        return todayWritingSVC.getTodayWritingList()
    }

    @QueryMapping
    @GraphQLPayload
    fun getTodayWritingView(@Argument seq:Int,
                            @ContextValue("userSeq", required = false) userSeq:Int?): BaseResponse<TodayWritingDTO> {
        requireLogin(userSeq)

        return todayWritingSVC.getTodayWritingView(seq)
    }

    @MutationMapping
    @GraphQLPayload
    fun likeTodayWriting(@Argument seq:Int,
                         @ContextValue("userSeq", required = false) userSeq:Int?): BaseResponse<TodayWritingLikeResponse> {
        val userSeq = requireLogin((userSeq))

        return todayWritingSVC.likeTodayWriting(seq, userSeq)
    }
}