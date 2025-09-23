package com.deeplink.trauma_journaling.biz.domain.writing

import com.deeplink.trauma_journaling.biz.domain.BaseVO
import java.util.*

data class WritingTopicVO (
        var rowNo: Int = 0,                     // 시트 상 행번호
        var topic: String ?= null,              // 주제
        var startDate: Date? = null,            // 시작일
        var endDate: Date? = null,              // 종료일
        var capacity: Int = 0,                  // 모집 인원
        var command: String ?= null,            // 글쓰기 지령
        override var seq: Int = 0,
        override var createDate: Date? = null,
        override var updateDate: Date? = null
) : BaseVO(seq, createDate, updateDate){
}