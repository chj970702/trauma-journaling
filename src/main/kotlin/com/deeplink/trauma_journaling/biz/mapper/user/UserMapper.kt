package com.deeplink.trauma_journaling.biz.mapper.user

import com.deeplink.trauma_journaling.biz.domain.user.UserVO
import com.deeplink.trauma_journaling.biz.mapper.DefaultMapper
import org.apache.ibatis.annotations.Mapper

@Mapper
interface UserMapper : DefaultMapper<UserVO> {
    fun findByEmail(email: String?): UserVO
    fun updateLastLogin(user: UserVO): Int
}