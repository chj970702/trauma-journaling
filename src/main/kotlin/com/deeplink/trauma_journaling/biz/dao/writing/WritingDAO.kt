package com.deeplink.trauma_journaling.biz.dao.writing

import com.deeplink.trauma_journaling.biz.domain.writing.WritingFilter
import com.deeplink.trauma_journaling.biz.dto.response.writing.MyProjectResponse
import com.deeplink.trauma_journaling.biz.dto.response.writing.WritingResponse
import org.apache.ibatis.annotations.Mapper

@Mapper
interface WritingDAO {
    fun isWithInApplyPeriod(topicSeq: Int): Boolean
    fun existByUserAndTopic(topicSeq: Int, userSeq: Int): Boolean
    fun insertApply(topicSeq: Int, userSeq: Int): Int
    fun insertWriting(content: String, userSeq: Int, topicSeq: Int): Int
    /** 현재 진행중인 프로젝트의 사용자별 글을 최신 4개까지 오래된 순서로 가져옴 **/
    fun getLatestUpTo4PerUserTopic(): List<WritingFilter>
    fun getWritingParticipation(userSeq: Int): List<WritingResponse>
    fun getMyProjectAndWritingList(userSeq: Int): List<MyProjectResponse>
}