package com.deeplink.trauma_journaling.biz.service.main

import com.deeplink.trauma_journaling.biz.dao.main.MainDAO
import com.deeplink.trauma_journaling.biz.dto.response.writing.OverviewResponse
import com.deeplink.trauma_journaling.biz.dto.response.writing.WritingMainResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class MainSVC(
    private val mainDAO: MainDAO
) {

    @Transactional(readOnly = true)
    fun hasWritingRecruiting(): Boolean {
        return mainDAO.hasWritingRecruiting()
    }

    @Transactional(readOnly = true)
    fun getWritingOverview(userSeq: Int): OverviewResponse {
        return mainDAO.getWritingOverview(userSeq)
    }

    @Transactional(readOnly = true)
    fun getMainProjectList(): List<WritingMainResponse> {
        return mainDAO.getMainProjectList()
    }
}