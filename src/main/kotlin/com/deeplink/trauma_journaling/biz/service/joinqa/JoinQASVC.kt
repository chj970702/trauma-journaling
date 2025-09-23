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
        if (req.size != joinQADAO.countQuestion()) throw AppException("비어있는 답변이 있습니다.")
        return joinQADAO.insert(userSeq, req)
    }

    @Transactional(readOnly = true)
    fun hasAnswerAllQuestion(userSeq: Int): Boolean {
        return joinQADAO.hasAnswerAllQuestion(userSeq)
    }
}