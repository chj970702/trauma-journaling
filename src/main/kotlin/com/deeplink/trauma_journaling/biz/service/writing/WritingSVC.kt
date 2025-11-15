package com.deeplink.trauma_journaling.biz.service.writing

import com.deeplink.trauma_journaling.biz.dao.writing.WritingDAO
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.writing.WritingResponse
import com.deeplink.trauma_journaling.exception.AppException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.util.HtmlUtils
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

@Service
class WritingSVC(
        private val writingDAO: WritingDAO
) {
    private val KST = ZoneId.of("Asia/Seoul")
    private val DTF = DateTimeFormatter.ofPattern("MM.dd.E", Locale.KOREAN)
    private fun Date.toLabel(): String = toInstant().atZone(KST).format(DTF)  // 05.17.금

    @Transactional
    fun applyWriting(topicSeq: Int, userSeq: Int): BaseResponse<Unit> {
        // 이미 신청한 프로젝트 확인
        if (writingDAO.existByUserAndTopic(topicSeq, userSeq)) throw AppException("이미 신청된 프로젝트입니다.")
        // 신청 일정 확인
        if (!writingDAO.isWithInApplyPeriod(topicSeq))         throw AppException("모집이 마감된 프로젝트입니다.\n다른 일정을 선택해주세요.")

        writingDAO.insertApply(topicSeq, userSeq)

        return BaseResponse(true, "글쓰기 신청이 완료되었습니다.")
    }

    @Transactional(readOnly = true)
    fun getWritingParticipation(userSeq: Int): List<WritingResponse> {
        val list = writingDAO.getWritingParticipation(userSeq)
        list.forEach { w->
            w.startLabel = w.startDate?.toLabel()
            w.endLabel   = w.endDate?.toLabel()
        }
        return list
    }

    @Transactional
    fun insertWriting(content: String, userSeq: Int, topicSeq: Int): BaseResponse<Unit> {
        val safe = HtmlUtils.htmlEscape(content)
        writingDAO.insertWriting(safe, userSeq, topicSeq)

        return BaseResponse(true, "글쓰기가 완료되었습니다.")
    }
}