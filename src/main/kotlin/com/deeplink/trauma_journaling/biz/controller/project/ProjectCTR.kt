package com.deeplink.trauma_journaling.biz.controller.project

import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.writing.WritingMainResponse
import com.deeplink.trauma_journaling.biz.service.project.ProjectSVC
import org.springframework.graphql.data.method.annotation.ContextValue
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.stereotype.Controller

/**
 *  프로젝트 페이지 API
 */
@Controller
class ProjectCTR(
        private val projectSVC: ProjectSVC
) {

    @MutationMapping
    fun recordProjectPageAccess(@ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<Unit> {
        return projectSVC.recordProjectPageAccess(userSeq)
    }

    @QueryMapping
    fun isProjectPageFirstAccess(@ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<Boolean> {
        return projectSVC.isFirstAccess(userSeq)
    }

    @QueryMapping
    fun getProjectList(@ContextValue("userSeq", required = false) userSeq: Int?): BaseResponse<List<WritingMainResponse>> {
        return projectSVC.getProjectList(userSeq)
    }
}