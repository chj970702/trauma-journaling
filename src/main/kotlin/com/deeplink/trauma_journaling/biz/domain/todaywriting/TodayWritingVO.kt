package com.deeplink.trauma_journaling.biz.domain.todaywriting

import com.deeplink.trauma_journaling.biz.domain.BaseVO
import java.util.*

data class TodayWritingVO (
        var rowNo: Int = 0,                 // 시트 상 행번호
        var title: String ?= null,          // 제목
        var subject: String? = null,        // 프로젝트 주제
        var tag: String? = null,            // 태그
        var content: String? = null,        // 본문
        override var seq: Int = 0,
        override var createDate: Date? = null,
        override var updateDate: Date? = null
) : BaseVO(seq, createDate, updateDate)
