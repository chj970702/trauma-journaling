package com.deeplink.trauma_journaling.biz.dao.joinqa

import com.deeplink.trauma_journaling.biz.dto.request.joinqa.AnswerRequest
import com.deeplink.trauma_journaling.biz.dto.response.joinqa.QuestionResponse
import org.apache.ibatis.annotations.Mapper

@Mapper
interface JoinQADAO {
    fun findAll(): List<QuestionResponse>
    fun insert(userSeq:Int, req: List<AnswerRequest>): Int
    fun countQuestion(): Int
    fun hasAnswerAllJoinQuestion(userSeq: Int): Boolean
}