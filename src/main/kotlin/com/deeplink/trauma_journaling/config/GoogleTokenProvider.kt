package com.deeplink.trauma_journaling.config

import com.google.auth.oauth2.GoogleCredentials
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Component

@Component
class GoogleTokenProvider(
    @Value("\${google.sheets.service-account-json}") private val json: Resource
) {

    // Sheets API 읽기 스코프
    private val scopes = listOf("https://www.googleapis.com/auth/spreadsheets.readonly")

    fun getAccessToken(): String {
        val creds = json.inputStream.use { input ->
            GoogleCredentials.fromStream(input).createScoped(scopes)
        }
        creds.refreshIfExpired()    // 토큰 갱신
        // accessToken 이 null 인 경우 한 번 더 refresh 시도
        val token = creds.accessToken ?: run {
            creds.refresh()
            creds.accessToken
        }

        return token.tokenValue
    }
}