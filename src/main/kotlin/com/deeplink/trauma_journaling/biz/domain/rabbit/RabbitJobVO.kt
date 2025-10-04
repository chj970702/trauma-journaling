package com.deeplink.trauma_journaling.biz.domain.rabbit

import com.deeplink.trauma_journaling.biz.domain.BaseVO
import java.util.*


data class RabbitJobVO(
        var jobId: String? = null,              // uuid
        var status: Status = Status.QUEUED,     // job 상태
        var attempt: Int = 0,                   // 시도 횟수 (1부터 시작)
        var maxAttempt: Int = 0,                // 시도 횟수 최대
        var errorMsg: String? = null,           // 에러 메시지
        override var seq: Int = 0,
        override var createDate: Date? = null,
        override var updateDate: Date? = null
): BaseVO(seq, createDate, updateDate) {
    enum class Status { QUEUED, RUNNING, SUCCESS, FAILED }
}