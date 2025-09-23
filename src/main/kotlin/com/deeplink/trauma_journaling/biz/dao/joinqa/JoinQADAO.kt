package com.deeplink.trauma_journaling.biz.dao.joinqa

import com.deeplink.trauma_journaling.biz.dto.request.joinqa.AnswerRequest
import com.deeplink.trauma_journaling.biz.dto.response.joinqa.QuestionResponse
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface JoinQADAO {
    fun findAll(): List<QuestionResponse>
    fun insert(@Param("userSeq") userSeq:Int, @Param("req") req: List<AnswerRequest>): Int
    fun countQuestion(): Int
    fun hasAnswerAllQuestion(userSeq: Int): Boolean
}