package com.deeplink.trauma_journaling.biz.service.joinqa

import com.deeplink.trauma_journaling.biz.dao.joinqa.JoinQADAO
import com.deeplink.trauma_journaling.biz.dto.request.joinqa.AnswerRequest
import com.deeplink.trauma_journaling.biz.dto.response.joinqa.QuestionResponse
import com.deeplink.trauma_journaling.exception.AppException
import jakarta.validation.Valid
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated

@Service
@Validated
class JoinQASVC(
        private val joinQADAO: JoinQADAO
) {
    @Transactional(readOnly = true)
    fun getJoinQuestion(): List<QuestionResponse> {
        return joinQADAO.findAll()
    }

    @Transactional
    fun saveAnswer(userSeq: Int, @Valid req: List<AnswerRequest>): Int {
        if (req.size != joinQADAO.countQuestion()) throw AppException("전체 질문 수와 제출한 답변 수가 일치하지 않습니다.")
        return joinQADAO.insert(userSeq, req)
    }

    @Transactional(readOnly = true)
    fun hasAnswerAllQuestion(userSeq: Int): Boolean {
        return joinQADAO.hasAnswerAllQuestion(userSeq)
    }
}