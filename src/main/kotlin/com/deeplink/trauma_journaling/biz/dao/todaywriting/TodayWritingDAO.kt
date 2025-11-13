package com.deeplink.trauma_journaling.biz.dao.todaywriting

import com.deeplink.trauma_journaling.biz.dao.DefaultDAO
import com.deeplink.trauma_journaling.biz.domain.todaywriting.TodayWritingVO
import org.apache.ibatis.annotations.Mapper

@Mapper
interface TodayWritingDAO : DefaultDAO<TodayWritingVO> {
    fun findOneByRowNo(rowNo: Int): TodayWritingVO?
    fun getTodayWriting(): TodayWritingVO
    fun getTodayWritingList():
}