package com.deeplink.trauma_journaling.biz.dto.response.sheet

data class SheetValueResponse (
    val range: String? = null,              // 시트 읽어들이는 범위
    val majorDimension: String? = null,     // ROWS: 행 단위 데이터, COLUMNS: 열 단위 데이터
    val values: List<List<Any?>>? = null    // 디멘션으로 읽은 values
)