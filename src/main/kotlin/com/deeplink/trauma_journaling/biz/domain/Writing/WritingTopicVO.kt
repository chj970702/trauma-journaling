package com.deeplink.trauma_journaling.biz.domain.Writing

import com.deeplink.trauma_journaling.biz.domain.BaseVO
import java.util.*

data class WritingTopicVO (
        var topic: String,              // 주제
        var startDate: Date,            // 시작일
        var endDate: Date,              // 종료일
        override var seq: Int? = null,
        override var createDate: Date? = null,
        override var updateDate: Date? = null
) : BaseVO(seq, createDate, updateDate){
}