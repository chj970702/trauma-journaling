package com.deeplink.trauma_journaling.biz.service.writing

import com.deeplink.trauma_journaling.biz.dao.writing.WritingTopicDAO
import com.deeplink.trauma_journaling.biz.domain.writing.WritingTopicVO
import com.deeplink.trauma_journaling.common.logger
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class WritingTopicSVC(
    private val writingTopicDAO: WritingTopicDAO
) {
    private val log = logger()
    @Transactional(rollbackFor = [Exception::class])
    fun upsertFromSheet(rowNo: Int, topic: String, startDate: Date, endDate: Date, capacity: Int, command: String) {
        val exist = writingTopicDAO.findOneByRowNo(rowNo);
        val wt    = WritingTopicVO(rowNo=rowNo, topic=topic, startDate=startDate, endDate=endDate,
                                    capacity=capacity, command = command)
        if (exist == null) {
            val result = writingTopicDAO.insert(wt)
            log.info("Insert writing topic {} rowNo={}", if (result > 0) "success" else "fail", rowNo)
        } else {
            val result = writingTopicDAO.update(wt)
            log.info("Update writing topic {} rowNo={}", if (result > 0) "success" else "fail", rowNo)
        }
    }
}