package com.deeplink.trauma_journaling.biz.controller.todaywriting

import com.deeplink.trauma_journaling.biz.service.todaywriting.TodayWritingSVC
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.stereotype.Controller

@Controller
class TodayWritingCTR(
    private val todayWritingSVC: TodayWritingSVC
) {
    @QueryMapping
    fun getTodayWritingList() {
        todayWritingSVC.getTodayWritingList()
    }
}