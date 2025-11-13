package com.deeplink.trauma_journaling.biz.controller.main

import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.main.MainResponse
import com.deeplink.trauma_journaling.biz.dto.response.todaywriting.TodayWritingDTO
import com.deeplink.trauma_journaling.biz.dto.response.writing.OverviewResponse
import com.deeplink.trauma_journaling.biz.dto.response.writing.WritingMainResponse
import com.deeplink.trauma_journaling.biz.service.main.MainSVC
import com.deeplink.trauma_journaling.biz.toplevel.requireLogin
import com.deeplink.trauma_journaling.common.GraphQLPayload
import org.springframework.graphql.data.method.annotation.ContextValue
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.stereotype.Controller

@Controller
class MainCTR (
    private val mainSVC: MainSVC
){

    @QueryMapping
    fun hasWritingRecruiting(): BaseResponse<Unit> {
        val result = mainSVC.hasWritingRecruiting()

        return BaseResponse(result, null)
    }

    @GraphQLPayload
    @QueryMapping
    fun getWritingOverview(@ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<OverviewResponse> {
        val userSeq = requireLogin(userSeq)

        return mainSVC.getWritingOverview(userSeq)
    }

    @QueryMapping
    fun getMainProjectList(): BaseResponse<List<WritingMainResponse>> {
        return mainSVC.getMainProjectList()
    }

    @QueryMapping
    fun getTodayWriting(): BaseResponse<TodayWritingDTO> {
        val dto = mainSVC.getTodayWriting()

        return dto
    }

    @GraphQLPayload
    @QueryMapping
    fun getMainAfterLogin(@ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<MainResponse> {
        val userSeq = requireLogin(userSeq)

        return mainSVC.getMainAfterLogin(userSeq)
    }

}