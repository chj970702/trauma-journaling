package com.deeplink.trauma_journaling.biz.dto.response.todaywriting

data class TodayWritingResponse(
    val totalCnt: Int
) {
    val todayWritingList: MutableList<TodayWritingDTO> = mutableListOf()
}