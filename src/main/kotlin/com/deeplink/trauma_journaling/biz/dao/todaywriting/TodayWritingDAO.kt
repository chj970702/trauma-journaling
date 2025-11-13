package com.deeplink.trauma_journaling.biz.dao.todaywriting

import com.deeplink.trauma_journaling.biz.dao.DefaultDAO
import com.deeplink.trauma_journaling.biz.domain.todaywriting.TodayWritingVO
import com.deeplink.trauma_journaling.biz.dto.response.todaywriting.TodayWritingDTO
import com.deeplink.trauma_journaling.biz.dto.response.todaywriting.TodayWritingResponse
import org.apache.ibatis.annotations.Mapper

@Mapper
interface TodayWritingDAO : DefaultDAO<TodayWritingVO> {
    fun findOneByRowNo(rowNo: Int): TodayWritingVO?
    fun getTodayWriting(): TodayWritingDTO
    fun getTodayWritingList(): TodayWritingResponse
    fun getTodayWritingView(seq: Int): TodayWritingDTO
    fun insertLike(writingSeq:Int, userSeq:Int): Int
    fun deleteLike(writingSeq:Int, userSeq:Int): Int
    fun updateLikeCnt(writingSeq:Int, delta:Int)
    fun getLikeCnt(writingSeq:Int): Int
}