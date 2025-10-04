package com.deeplink.trauma_journaling.biz.domain.rabbit

import com.deeplink.trauma_journaling.biz.domain.BaseVO
import java.util.*

data class BatchVO(
        var batchId: String? = null,
        var total: Int = 0,
        var success: Int = 0,
        var fail: Int = 0,
        var status: Status = Status.RUNNING,
        var notifyYn: String? = "N",
        var completedDate: Date? = null,
        var notifiedDate: Date? = null,
        override var seq: Int = 0,
        override var createDate: Date? = null,
        override var updateDate: Date? = null
): BaseVO(seq, createDate, updateDate) {
    enum class Status { RUNNING, DONE}
}