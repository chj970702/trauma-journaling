package com.deeplink.trauma_journaling.biz.service.joinqa

import com.deeplink.trauma_journaling.biz.dao.joinqa.JoinQADAO
import com.deeplink.trauma_journaling.biz.dto.request.joinqa.AnswerRequest
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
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
    fun getJoinQuestion(): BaseResponse<List<QuestionResponse>> {
        val result = joinQADAO.findAll()

        return BaseResponse(true, null, result)
    }

    @Transactional
    fun saveAnswer(userSeq: Int, @Valid req: List<AnswerRequest>): BaseResponse<Unit> {
        if (req.size != joinQADAO.countQuestion()) throw AppException("전체 질문 수와 제출한 답변 수가 일치하지 않습니다.")
        joinQADAO.insert(userSeq, req)

        return BaseResponse(true, "정보입력 저장이 완료되었습니다.")
    }

    @Transactional(readOnly = true)
    fun hasAnswerAllJoinQuestion(userSeq: Int): Boolean {
        return joinQADAO.hasAnswerAllJoinQuestion(userSeq)
    }
}