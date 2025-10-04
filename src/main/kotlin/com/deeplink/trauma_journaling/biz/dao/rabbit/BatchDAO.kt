package com.deeplink.trauma_journaling.biz.dao.rabbit

import com.deeplink.trauma_journaling.biz.dao.DefaultDAO
import com.deeplink.trauma_journaling.biz.domain.rabbit.BatchVO
import org.apache.ibatis.annotations.Mapper

@Mapper
interface BatchDAO : DefaultDAO<BatchVO> {
    fun incSuccessAndCheckComplete(batchId: String): Boolean
    fun updateWhenComplete(batchId: String, status: BatchVO.Status)
}