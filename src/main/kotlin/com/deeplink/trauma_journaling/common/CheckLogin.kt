package com.deeplink.trauma_journaling.common

import com.deeplink.trauma_journaling.exception.AppException

/**
 *  클래스 없는 “톱레벨 함수"
 *  static으로 컴파일 됨
 */
fun requireLogin(userSeq: Int?): Int =
        userSeq ?: throw AppException("로그인이 필요합니다.")