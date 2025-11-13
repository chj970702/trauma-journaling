package com.deeplink.trauma_journaling.biz.service.todaywriting

import com.deeplink.trauma_journaling.biz.dao.todaywriting.TodayWritingDAO
import com.deeplink.trauma_journaling.biz.domain.todaywriting.TodayWritingVO
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.todaywriting.TodayWritingDTO
import com.deeplink.trauma_journaling.biz.dto.response.todaywriting.TodayWritingLikeResponse
import com.deeplink.trauma_journaling.biz.dto.response.todaywriting.TodayWritingResponse
import com.deeplink.trauma_journaling.common.logger
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TodayWritingSVC(
        private val todayWritingDAO: TodayWritingDAO
) {
    private val log = logger()
    @Transactional(rollbackFor = [Exception::class])
    fun upsertFromSheet(rowNo:Int, title:String, subject:String, tag:String, content:String) {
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
    fun getTodayWritingList(): BaseResponse<TodayWritingResponse> {
        val result =  todayWritingDAO.getTodayWritingList()

        return BaseResponse(true, null, result)
    }

    @Transactional(readOnly = true)
    fun getTodayWritingView(seq:Int): BaseResponse<TodayWritingDTO> {
        val result = todayWritingDAO.getTodayWritingView(seq)
        result.formatDate()

        return BaseResponse(true, null, result)
    }

    @Transactional
    fun likeTodayWriting(writingSeq:Int, userSeq:Int): BaseResponse<TodayWritingLikeResponse> {
        val inserted = todayWritingDAO.insertLike(writingSeq, userSeq)
        val liked: Boolean
        val delta: Int

        if (inserted == 1) {
            liked = true
            delta = 1
        } else {
            todayWritingDAO.deleteLike(writingSeq, userSeq)
            liked = false
            delta = -1
        }
        todayWritingDAO.updateLikeCnt(writingSeq, delta)

        val likeCnt = todayWritingDAO.getLikeCnt(writingSeq)

        return BaseResponse(true, null, TodayWritingLikeResponse(likeCnt, liked))
    }
}