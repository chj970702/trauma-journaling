package com.deeplink.trauma_journaling.biz.domain

import java.util.*


/*
    kotlin은 클래스와 메서드가 기본적으로 final
    final class 상속 불가
    open 명시 필요
 */
open class BaseVO (
    val seq: String,                // 일련번호
    val createDate: Date,           // 생성일
    val updateDate: Date            // 갱신일
) {


}