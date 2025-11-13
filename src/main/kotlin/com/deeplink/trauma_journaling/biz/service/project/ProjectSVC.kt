package com.deeplink.trauma_journaling.biz.service.project

import com.deeplink.trauma_journaling.biz.dao.user.UserDAO
import com.deeplink.trauma_journaling.biz.dao.writing.WritingTopicDAO
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.writing.WritingMainResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProjectSVC(
        private val userDAO: UserDAO,
        private val writingTopicDAO: WritingTopicDAO
) {
    @Transactional
    fun recordProjectPageAccess(userSeq: Int?): BaseResponse<Unit> {
        if (userSeq == null) return BaseResponse(true, null, null)

        userDAO.insertProjectPageAccess(userSeq)
        return BaseResponse(true, null, null)
    }

    @Transactional(readOnly = true)
    fun isFirstAccess(userSeq: Int?): BaseResponse<Boolean> {
        if (userSeq == null) return BaseResponse(true, null, false)

        val isFirst = userDAO.getIsFirstAccess(userSeq)
        return BaseResponse(true, null, isFirst)
    }

    @Transactional(readOnly = true)
    fun getProjectList(userSeq: Int?): BaseResponse<List<WritingMainResponse>> {
        val result = writingTopicDAO.getProjectList(userSeq)

        return BaseResponse(true, null, result)
    }

}