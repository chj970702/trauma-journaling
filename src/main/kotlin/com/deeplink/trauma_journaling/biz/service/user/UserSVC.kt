package com.deeplink.trauma_journaling.biz.service.user

import com.deeplink.trauma_journaling.biz.domain.user.UserVO
import com.deeplink.trauma_journaling.biz.mapper.user.UserMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class UserSVC(
       private val userMapper: UserMapper
) {
    @Transactional(readOnly = true)
    fun findByEmail(email: String?): UserVO? = userMapper.findByEmail(email)

    fun insert(user: UserVO) = userMapper.insert(user)

    fun updateLastLogin(user: UserVO) = userMapper.updateLastLogin(user)
}