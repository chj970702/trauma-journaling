package com.deeplink.trauma_journaling.biz.service.user

import com.deeplink.trauma_journaling.biz.domain.user.OAuth2UserInfoFactory
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService
import org.springframework.security.oauth2.core.OAuth2AuthenticationException
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service

@Service
class CustomOAuth2UserSVC : OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private val delegate = DefaultOAuth2UserService()

    override fun loadUser(userRequest: OAuth2UserRequest) : OAuth2User {
        val registration = userRequest.clientRegistration
        val regId        = registration.registrationId
        val loaded       = delegate.loadUser(userRequest)
        val attributes   = loaded.attributes as Map<String, Any>
        val info         = OAuth2UserInfoFactory.from(regId, attributes)

        if (info.providerId.isNullOrBlank() || info.email.isNullOrBlank()) {
            throw OAuth2AuthenticationException("Missing providerId or Email ($regId)")
        }

        return loaded
    }

}