package com.deeplink.trauma_journaling.biz.service.writing

import com.deeplink.trauma_journaling.biz.dao.writing.WritingDAO
import com.deeplink.trauma_journaling.exception.AppException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.util.HtmlUtils

@Service
class WritingSVC(
        private val writingDAO: WritingDAO
) {
    @Transactional
    fun applyWriting(topicSeq: Int, userSeq: Int): Int {
        // 이미 신청한 프로젝트 확인
        if (writingDAO.existByUserAndTopic(topicSeq, userSeq)) throw AppException("이미 신청된 프로젝트입니다.")
        // 신청 일정 확인
        if (!writingDAO.isWithInApplyPeriod(topicSeq))         throw AppException("모집이 마감된 프로젝트입니다.\n다른 일정을 선택해주세요.")

        val result = writingDAO.insertApply(topicSeq, userSeq)

        return result
    }

    @Transactional
    fun insertWriting(content: String, userSeq: Int, topicSeq: Int): Int {
        val safe = HtmlUtils.htmlEscape(content)

        return writingDAO.insertWriting(safe, userSeq, topicSeq)
    }
}