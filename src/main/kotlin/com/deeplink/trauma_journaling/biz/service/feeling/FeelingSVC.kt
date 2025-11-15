package com.deeplink.trauma_journaling.biz.service.feeling

import com.deeplink.trauma_journaling.biz.constant.MoodWeather
import com.deeplink.trauma_journaling.biz.dao.feeling.FeelingDAO
import com.deeplink.trauma_journaling.biz.dto.request.feeling.FeelingAnswerRequest
import com.deeplink.trauma_journaling.biz.dto.response.feeling.FeelingQuestionResponse
import com.deeplink.trauma_journaling.exception.AppException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class FeelingSVC(
        private val feelingDAO: FeelingDAO
) {
    @Transactional(readOnly = true)
    fun getFeelingQuestion(): List<FeelingQuestionResponse> {
        return feelingDAO.findAll()
    }

    @Transactional
    fun saveFeelingAnswer(userSeq: Int, req: FeelingAnswerRequest) {
        if (req.questionOptionList.size != feelingDAO.countQuestion()) {
            throw AppException("전체 질문 수와 제출한 답변 수가 일치하지 않습니다.")
        }
        val scoreList   = feelingDAO.getScoreList(req.questionOptionList)
        val totalScore  = scoreList.sumOf { it ?: 0.0 }
        val normalized  = (totalScore * 100 / 28).toInt()
        val moodWeather = MoodWeather.fromScore(normalized)
        feelingDAO.insertAnswer(userSeq, req)
        feelingDAO.insertResult(normalized, moodWeather, req.topicSeq, userSeq)
    }

    @Transactional(readOnly = true)
    fun hasAnswerAllFeelingQuestion(userSeq:Int, topicSeq:Int): Boolean {
        return feelingDAO.hasAnswerAllFeelingQuestion(userSeq, topicSeq)
    }
}