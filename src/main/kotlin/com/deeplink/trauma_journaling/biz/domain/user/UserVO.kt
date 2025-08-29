package com.deeplink.trauma_journaling.biz.domain.user

import com.deeplink.trauma_journaling.biz.domain.BaseVO
import java.util.*

// TODO: DTO를 안만들고 VO 안에서 DB 매핑과 클라이언트 요청/응답 바인딩도 가능하도록 할수있을까..
class UserVO(
    seq: String,
    createDate: Date,
    updateDate: Date,
    val id: String,         // 사용자 id
    val pw: String,         // 사용자 pw
    val pwSalt: String,     // 사용자 비밀번호 해싱 솔트값 (다른 암호화 쓸수도)
    val name: String,       // 사용자 이름
    val email: String,      // 이메일
    val phone: String       // 연락처
) : BaseVO(seq, createDate, updateDate) {

}