package com.deeplink.trauma_journaling.biz.dao.main

import com.deeplink.trauma_journaling.biz.dto.response.writing.OverviewResponse
import com.deeplink.trauma_journaling.biz.dto.response.writing.WritingMainResponse
import org.apache.ibatis.annotations.Mapper

@Mapper
interface MainDAO {
    fun hasWritingRecruiting(): Boolean
    fun getWritingOverview(userSeq: Int): OverviewResponse
    fun getMainProjectList(): List<WritingMainResponse>
}