package com.deeplink.trauma_journaling.biz.controller.main

import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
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
    fun hasWritingRecruiting(): BaseResponse {
        val result = mainSVC.hasWritingRecruiting()

        return BaseResponse(result, null)
    }

    @GraphQLPayload
    @QueryMapping
    fun getWritingOverview(@ContextValue("userSeq", required = false) userSeq: Int?): OverviewResponse {
        val userSeq = requireLogin(userSeq)

        return mainSVC.getWritingOverview(userSeq)
    }

    @QueryMapping
    fun getMainProjectList(): List<WritingMainResponse> {
        return mainSVC.getMainProjectList()
    }
}