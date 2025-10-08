package com.deeplink.trauma_journaling.biz.dao.rabbit

import com.deeplink.trauma_journaling.biz.dao.DefaultDAO
import com.deeplink.trauma_journaling.biz.domain.rabbit.BatchVO
import org.apache.ibatis.annotations.Mapper

@Mapper
interface BatchDAO : DefaultDAO<BatchVO> {
    fun incSuccessAndCheckComplete(batchId: String): Boolean
    fun incFailAndCheckComplete(batchId: String): Boolean
    fun updateDone(batchId: String, status: BatchVO.Status)
    fun getResult(batchId: String): Map<String, Int>
    fun updateNotifyStatus(batchId: String)
}