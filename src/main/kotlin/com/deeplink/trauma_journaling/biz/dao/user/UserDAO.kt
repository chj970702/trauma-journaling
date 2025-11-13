package com.deeplink.trauma_journaling.biz.dao.user

import com.deeplink.trauma_journaling.biz.dao.DefaultDAO
import com.deeplink.trauma_journaling.biz.domain.user.UserVO
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.writing.OverviewResponse
import org.apache.ibatis.annotations.Mapper

@Mapper
interface UserDAO : DefaultDAO<UserVO> {
    fun findByEmail(email: String?): UserVO?
    fun findLocalByEmail(email: String?): UserVO?
    fun updateLastLogin(user: UserVO): Int
    fun updateNotiEmail(userSeq: Int, email: String?): Int
    fun findBySocialInfo(provider:String, providerId:String?): UserVO
    fun getWritingOverview(userSeq: Int): OverviewResponse
    fun insertProjectPageAccess(userSeq: Int)
    fun getIsFirstAccess(userSeq: Int): Boolean
}