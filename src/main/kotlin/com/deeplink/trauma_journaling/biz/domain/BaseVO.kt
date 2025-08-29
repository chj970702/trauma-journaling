package com.deeplink.trauma_journaling.biz.domain

import java.util.*


/*
    kotlin은 클래스와 메서드가 기본적으로 final
    final class 상속 불가
    open 명시 필요
    변수 앞에 open
    
    val은 final (setter가 없다)
    var은 setter가 있다
 */
open class BaseVO (
    open var seq: Int? = null,                // 일련번호
    open var createDate: Date? = null,        // 생성일
    open var updateDate: Date? = null         // 갱신일
) {


}