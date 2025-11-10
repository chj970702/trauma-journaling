package com.deeplink.trauma_journaling.biz.dto.response.writing

data class OverviewResponse(
    val projectCnt: Int,
    val writingCnt: Int,
    val replyCnt: Int
)