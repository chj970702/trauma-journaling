package com.deeplink.trauma_journaling.biz.domain.user

import com.deeplink.trauma_journaling.biz.domain.BaseVO
import java.util.*

// TODO: DTO를 안만들고 VO 안에서 DB 매핑과 클라이언트 요청/응답 바인딩도 가능하도록 할수있을까..
enum class AuthProvider {GOOGLE, KAKAO, NAVER, LOCAL}

data class UserVO(
        var provider: String? = null,           // 인증 제공
        var providerId: String? = null,         // 인증 고유 식별자
        var email: String? = null,              // 이메일
        var pw: String? = null,                 // 사용자 암호
        var pwSalt: String? = null,             // 사용자 암호 해싱 (다른 암호화 쓸수도?)
        override var seq: Int? = null,
        override var createDate: Date? = null,
        override var updateDate: Date? = null
) : BaseVO(seq, createDate, updateDate)