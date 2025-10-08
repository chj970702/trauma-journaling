package com.deeplink.trauma_journaling.biz.dao.thought

import com.deeplink.trauma_journaling.biz.dao.DefaultDAO
import com.deeplink.trauma_journaling.biz.domain.thought.ThoughtVO
import com.deeplink.trauma_journaling.biz.dto.thought.ThoughtCSVRow
import org.apache.ibatis.annotations.Mapper

@Mapper
interface ThoughtDAO : DefaultDAO<ThoughtVO> {
    fun getThoughtByBatch(batchId: String): List<ThoughtVO>
    fun updateHtmlAndQuestion(row: ThoughtCSVRow): Int
}