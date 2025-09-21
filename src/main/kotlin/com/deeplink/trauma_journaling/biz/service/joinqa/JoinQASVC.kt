package com.deeplink.trauma_journaling.biz.service.joinqa

import com.deeplink.trauma_journaling.biz.dao.joinqa.JoinQADAO
import com.deeplink.trauma_journaling.biz.dto.request.joinqa.AnswerRequest
import com.deeplink.trauma_journaling.biz.dto.response.joinqa.QuestionResponse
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
        return joinQADAO.insert(userSeq, req)
    }
}