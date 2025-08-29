package com.deeplink.trauma_journaling.biz.service.login

import com.deeplink.trauma_journaling.biz.mapper.user.UserMapper
import org.springframework.stereotype.Service

@Service
class LoginSVC(
    private val userMapper: UserMapper
) {
}