package com.deeplink.trauma_journaling.biz.obj.user

import com.deeplink.trauma_journaling.biz.domain.user.AuthProvider

interface OAuth2UserInfo {
    val provider: AuthProvider
    val providerId: String
    val email: String
}

// Google (OAuth2 /userinfo)
class GoogleUserInfo(private val attrs: Map<String, Any>) : OAuth2UserInfo {
    override val provider   = AuthProvider.GOOGLE
    override val providerId = attrs["sub"]?.toString() ?: ""
    override val email      = attrs["email"].toString()
}

// Kakao (v2/user/me)
class KakaoUserInfo(private val attrs: Map<String, Any>) : OAuth2UserInfo {
    override val provider   = AuthProvider.KAKAO
    override val providerId = attrs["id"]?.toString() ?: ""
    private val account     = attrs["kakao_account"] as? Map<*, *> ?: emptyMap<String, Any>()
    private val props       = attrs["properties"] as? Map<*, *> ?: emptyMap<String, Any>()
    override val email      = account["email"].toString()
}

// Naver (/v1/nid/me)
class NaverUserInfo(private val attrs: Map<String, Any>) : OAuth2UserInfo {
    override val provider   = AuthProvider.NAVER
    private val resp        = attrs["response"] as? Map<*, *> ?: emptyMap<String, Any>()
    override val providerId = resp["id"]?.toString() ?: ""
    override val email      = resp["email"].toString()
}

object OAuth2UserInfoFactory {
    fun from(registrationId: String, attributes: Map<String, Any>): OAuth2UserInfo =
            when (registrationId.lowercase()) {
                "google" -> GoogleUserInfo(attributes)
                "kakao"  -> KakaoUserInfo(attributes)
                "naver"  -> NaverUserInfo(attributes)
                else -> error("Unsupported provider: $registrationId")
            }
}