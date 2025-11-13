package com.deeplink.trauma_journaling.biz.service.main

import com.deeplink.trauma_journaling.biz.dao.feeling.FeelingDAO
import com.deeplink.trauma_journaling.biz.dao.todaywriting.TodayWritingDAO
import com.deeplink.trauma_journaling.biz.dao.user.UserDAO
import com.deeplink.trauma_journaling.biz.dao.writing.WritingDAO
import com.deeplink.trauma_journaling.biz.dao.writing.WritingTopicDAO
import com.deeplink.trauma_journaling.biz.domain.todaywriting.TodayWritingVO
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.main.MainResponse
import com.deeplink.trauma_journaling.biz.dto.response.todaywriting.TodayWritingDTO
import com.deeplink.trauma_journaling.biz.dto.response.writing.OverviewResponse
import com.deeplink.trauma_journaling.biz.dto.response.writing.WritingMainResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class MainSVC(
    private val writingTopicDAO: WritingTopicDAO,
    private val todayWritingDAO: TodayWritingDAO,
    private val userDAO: UserDAO,
    private val feelingDAO: FeelingDAO,
    private val writingDAO: WritingDAO,
) {

    @Transactional(readOnly = true)
    fun hasWritingRecruiting(): Boolean {
        return writingTopicDAO.hasWritingRecruiting()
    }

    @Transactional(readOnly = true)
    fun getWritingOverview(userSeq: Int): BaseResponse<OverviewResponse> {
        val dto = userDAO.getWritingOverview(userSeq)

        return BaseResponse(true, null, dto)
    }

    @Transactional(readOnly = true)
    fun getMainProjectList(): BaseResponse<List<WritingMainResponse>> {
        val result = writingTopicDAO.getMainProjectList()

        return BaseResponse(true, null, result)
    }

    @Transactional(readOnly = true)
    fun getTodayWriting(): BaseResponse<TodayWritingDTO> {
        val result = todayWritingDAO.getTodayWriting()
        result.formatDate()

        return BaseResponse(true, null, result)
    }

    @Transactional(readOnly = true)
    fun getMainAfterLogin(userSeq: Int): BaseResponse<MainResponse> {
        val user = userDAO.findOneBySeq(userSeq)
        val id   = user.email?.substringBefore("@")
        val feeling  = feelingDAO.getFeelingResult(userSeq)
        val overview = userDAO.getWritingOverview(userSeq)
        val projectList = writingDAO.getMyProjectAndWritingList(userSeq)
        val mainResponse = MainResponse(id, feeling?.score,
            feeling?.weather, feeling?.feedback,
            overview.projectCnt, overview.writingCnt,
            overview.replyCnt, projectList)

        return BaseResponse(true, null, mainResponse)
    }
}