package com.deeplink.trauma_journaling.biz.service.todaywriting

import com.deeplink.trauma_journaling.biz.dao.todaywriting.TodayWritingDAO
import com.deeplink.trauma_journaling.biz.domain.todaywriting.TodayWritingVO
import com.deeplink.trauma_journaling.common.logger
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TodayWritingSVC(
        private val todayWritingDAO: TodayWritingDAO
) {
    private val log = logger()
    @Transactional(rollbackFor = [Exception::class])
    fun upsertFromSheet(rowNo: Int, title: String, subject: String, tag: String, content: String) {
        val exist = todayWritingDAO.findOneByRowNo(rowNo)
        val wt    = TodayWritingVO(rowNo, title, subject, tag, content)
        if (exist == null) {
            val result = todayWritingDAO.insert(wt)
            log.info("Insert today writing {} rowNo={}", if (result > 0) "success" else "fail", rowNo)
        } else {
            val result = todayWritingDAO.update(wt)
            log.info("Update today writing {} rowNo={}", if (result > 0) "success" else "fail", rowNo)
        }
    }

    @Transactional(readOnly = true)
    fun getTodayWritingList() {
        todayWritingDAO.getTodayWritingList()
    }
}