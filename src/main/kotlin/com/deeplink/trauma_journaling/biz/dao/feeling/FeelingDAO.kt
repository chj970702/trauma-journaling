package com.deeplink.trauma_journaling.biz.dao.feeling

import com.deeplink.trauma_journaling.biz.constant.MoodWeather
import com.deeplink.trauma_journaling.biz.dto.request.feeling.FeelingAnswerRequest
import com.deeplink.trauma_journaling.biz.dto.request.feeling.FeelingQuestionOption
import com.deeplink.trauma_journaling.biz.dto.response.feeling.FeelingQuestionResponse
import com.deeplink.trauma_journaling.biz.dto.response.feeling.FeelingResultResponse
import org.apache.ibatis.annotations.Mapper

@Mapper
interface FeelingDAO {
    fun findAll(): List<FeelingQuestionResponse>
    fun countQuestion(): Int
    fun insertAnswer(userSeq: Int, req: FeelingAnswerRequest): Int
    fun insertResult(score: Int, moodWeather: MoodWeather, topicSeq: Int, userSeq: Int)
    fun hasAnswerAllFeelingQuestion(userSeq: Int, topicSeq:Int): Boolean
    fun getFeelingResult(userSeq: Int): FeelingResultResponse?
    fun getScoreList(list: List<FeelingQuestionOption>): List<Double>
}