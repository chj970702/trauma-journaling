package com.deeplink.trauma_journaling.biz.dao.user

import com.deeplink.trauma_journaling.biz.domain.user.UserVO
import com.deeplink.trauma_journaling.biz.dao.DefaultDAO
import com.deeplink.trauma_journaling.biz.dto.request.LocalLoginRequest
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface UserDAO : DefaultDAO<UserVO> {
    fun findByEmail(email: String?): UserVO?
    fun findLocalByEmail(email: String?): UserVO?
    fun updateLastLogin(user: UserVO): Int
    fun updateEmail(@Param("seq") seq: Int, @Param("email") email: String?): Int
    fun findBySocialInfo(@Param("provider") provider:String,
                         @Param("providerId") providerId:String?): UserVO
}