package com.deeplink.trauma_journaling.biz.service.main

import com.deeplink.trauma_journaling.biz.dao.todaywriting.TodayWritingDAO
import com.deeplink.trauma_journaling.biz.dao.user.UserDAO
import com.deeplink.trauma_journaling.biz.dao.writing.WritingTopicDAO
import com.deeplink.trauma_journaling.biz.domain.todaywriting.TodayWritingVO
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.writing.OverviewResponse
import com.deeplink.trauma_journaling.biz.dto.response.writing.WritingMainResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class MainSVC(
        private val writingTopicDAO: WritingTopicDAO,
        private val todayWritingDAO: TodayWritingDAO,
        private val userDAO: UserDAO,

) {

    @Transactional(readOnly = true)
    fun hasWritingRecruiting(): Boolean {
        return writingTopicDAO.hasWritingRecruiting()
    }

    @Transactional(readOnly = true)
    fun getWritingOverview(userSeq: Int): BaseResponse<OverviewResponse> {
        return userDAO.getWritingOverview(userSeq)
    }

    @Transactional(readOnly = true)
    fun getMainProjectList(): List<WritingMainResponse> {
        return writingTopicDAO.getMainProjectList()
    }

    @Transactional(readOnly = true)
    fun getTodayWriting(): TodayWritingVO {
        return todayWritingDAO.getTodayWriting()
    }

    @Transactional(readOnly = true)
    fun getMainAfterLogin(userSeq: Int) {

    }
}