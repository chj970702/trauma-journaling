package com.deeplink.trauma_journaling.biz.dao.user

import com.deeplink.trauma_journaling.biz.domain.user.UserVO
import com.deeplink.trauma_journaling.biz.dao.DefaultDAO
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface UserDAO : DefaultDAO<UserVO> {
    fun findByEmail(email: String?): UserVO
    fun updateLastLogin(email: String?): Int
    fun updateEmail(@Param("seq") seq: Int, @Param("email") email: String?): Int
}