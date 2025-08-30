package com.deeplink.trauma_journaling.biz.service.user

import com.deeplink.trauma_journaling.biz.domain.user.UserVO
import com.deeplink.trauma_journaling.biz.mapper.user.UserMapper
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class LoginSVC(
    private val userSVC:    UserSVC
) {
    @Transactional(rollbackFor = [Exception::class])
    fun save(regId: String, user: OAuth2User): String {
        val email = when (regId) {
            "google" -> user.getAttribute<String>("email")
            "naver"  -> user.getAttribute<Map<String, Any>>("response")?.get("email") as? String
            "kakao"  -> user.getAttribute<Map<String, Any>>("kakao_account")?.get("email") as? String
            else     -> null
        }
        val providerId = when (regId) {
            "google" -> user.getAttribute<String>("sub")
            "naver"  -> user.getAttribute<Map<String, Any>>("response")?.get("id") as? String
            "kakao"  -> user.getAttribute<Number>("id").toString()
            else     -> null
        }

        val exist = userSVC.findByEmail(email);
        if (exist != null) {
            userSVC.updateLastLogin(exist)
        } else {
            val newUser = UserVO(provider = regId, providerId = providerId, email = email)
            userSVC.insert(newUser)
        }
        return """{"ok":true}""";
    }
}