package com.deeplink.trauma_journaling.biz.dto.response.main

import com.deeplink.trauma_journaling.biz.dto.response.writing.MyProjectResponse

data class MainResponse(
        val userId: String?,
        val score: Int?,
        val weather: String?,
        val feedBack: String?,
        val projectCnt: Int?,
        val writingCnt: Int?,
        val replyCnt: Int?,
        val projectList: List<MyProjectResponse>
)