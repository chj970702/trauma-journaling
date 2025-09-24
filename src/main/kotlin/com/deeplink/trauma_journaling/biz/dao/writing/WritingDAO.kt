package com.deeplink.trauma_journaling.biz.dao.writing

import org.apache.ibatis.annotations.Mapper

@Mapper
interface WritingDAO {
    fun isWithInApplyPeriod(topicSeq: Int): Boolean
    fun existByUserAndTopic(topicSeq: Int, userSeq: Int): Boolean
    fun insertApply(topicSeq: Int, userSeq: Int): Int
    fun insertWriting(content: String, userSeq: Int, topicSeq: Int): Int
}