package com.deeplink.trauma_journaling.biz.dao.writing

import com.deeplink.trauma_journaling.biz.dto.response.writing.WritingResponse
import com.deeplink.trauma_journaling.biz.domain.writing.WritingFilter
import org.apache.ibatis.annotations.Mapper

@Mapper
interface WritingDAO {
    fun isWithInApplyPeriod(topicSeq: Int): Boolean
    fun existByUserAndTopic(topicSeq: Int, userSeq: Int): Boolean
    fun insertApply(topicSeq: Int, userSeq: Int): Int
    fun insertWriting(content: String, userSeq: Int, topicSeq: Int): Int
    fun getLatestUpTo4PerUserTopic(): List<WritingFilter>
    fun getWritingParticipation(userSeq: Int): List<WritingResponse>
}