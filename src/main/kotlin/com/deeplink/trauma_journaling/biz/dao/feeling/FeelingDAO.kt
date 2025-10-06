package com.deeplink.trauma_journaling.biz.dao.feeling

import com.deeplink.trauma_journaling.biz.dto.request.feeling.FeelingAnswerRequest
import com.deeplink.trauma_journaling.biz.dto.response.feeling.FeelingQuestionResponse
import org.apache.ibatis.annotations.Mapper

@Mapper
interface FeelingDAO {
    fun findAll(): List<FeelingQuestionResponse>
    fun countQuestion(): Int
    fun insert(userSeq: Int, req: List<FeelingAnswerRequest>): Int
    fun hasAnswerAllQuestion(userSeq: Int, topicSeq:Int): Boolean
}