package com.deeplink.trauma_journaling.biz.dto.response.todaywriting

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

data class TodayWritingDTO(
        var seq: Int? = null,
        var subject: String? = null,
        var content: String? = null,
        var date: String? = null,
        var likeCnt: Int? = null,
) {
    fun formatDate() {
        if (date.isNullOrBlank()) return

        // 1) 현재 DB에서 넘어오는 문자열 포맷
        val parser = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        // 2) 출력하고 싶은 포맷
        val formatter = DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 E요일", Locale.KOREAN)
        // 3) 문자열 → LocalDateTime 변환
        val localDateTime = LocalDateTime.parse(date, parser)
        // 4) LocalDateTime → 원하는 문자열로 포맷
        date = localDateTime.format(formatter)
    }
}