package com.deeplink.trauma_journaling.biz.dao.writing

import com.deeplink.trauma_journaling.biz.dao.DefaultDAO
import com.deeplink.trauma_journaling.biz.domain.writing.WritingTopicVO
import org.apache.ibatis.annotations.Mapper

@Mapper
interface WritingTopicDAO : DefaultDAO<WritingTopicVO> {
    fun findOneByRowNo(rowNo: Int): WritingTopicVO?
}