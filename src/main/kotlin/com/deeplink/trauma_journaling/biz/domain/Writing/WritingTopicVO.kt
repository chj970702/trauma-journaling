package com.deeplink.trauma_journaling.biz.domain.Writing

import com.deeplink.trauma_journaling.biz.domain.BaseVO
import java.util.*

data class WritingTopicVO (
        var rowNo: Int = 0,                             // 시트 상 행번호
        var topic: String ?= null,                      // 주제
        var startDate: Date? = null,               // 시작일
        var endDate: Date? = null,                 // 종료일
        override var seq: Int? = null,
        override var createDate: Date? = null,
        override var updateDate: Date? = null
) : BaseVO(seq, createDate, updateDate){
}