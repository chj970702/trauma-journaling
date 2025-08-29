package com.deeplink.trauma_journaling.biz.service.user

import com.deeplink.trauma_journaling.biz.domain.user.OAuth2UserInfoFactory
import com.deeplink.trauma_journaling.biz.domain.user.UserVO
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService
import org.springframework.security.oauth2.core.OAuth2AuthenticationException
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CustomOAuth2UserSVC(private val userSVC: UserSVC) : OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private val delegate = DefaultOAuth2UserService()

    @Transactional
    override fun loadUser(userRequest: OAuth2UserRequest) : OAuth2User {
        val registration = userRequest.clientRegistration
        val regId = registration.registrationId
        val loaded = delegate.loadUser(userRequest)
        val attributes = loaded.attributes as Map<String, Any>
        val info = OAuth2UserInfoFactory.from(regId, attributes)

        if (info.providerId.isBlank()) {
            throw OAuth2AuthenticationException("Missing providerId ($regId)")
        }

        val user = userSVC.findByEmail(info.email)
        if (user != null) {
            userSVC.updateLastLogin(user)
        } else {
            val user = UserVO(
                    provider   = info.provider.name.lowercase(),
                    providerId = info.providerId,
                    email      = info.email)
            userSVC.insert(user)
        }

        return loaded
    }

}