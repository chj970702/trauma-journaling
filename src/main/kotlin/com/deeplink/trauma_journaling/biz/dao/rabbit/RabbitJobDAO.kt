package com.deeplink.trauma_journaling.biz.dao.rabbit

import com.deeplink.trauma_journaling.biz.dao.DefaultDAO
import com.deeplink.trauma_journaling.biz.domain.rabbit.RabbitJobVO
import org.apache.ibatis.annotations.Mapper

@Mapper
interface RabbitJobDAO : DefaultDAO<RabbitJobVO> {
    fun updateRunning(jobId: String, status: RabbitJobVO.Status): Int
}