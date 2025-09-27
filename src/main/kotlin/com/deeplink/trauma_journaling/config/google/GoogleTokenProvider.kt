package com.deeplink.trauma_journaling.config.google

import com.google.auth.oauth2.GoogleCredentials
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import java.time.Instant

@Component
class GoogleTokenProvider(
        @Value("\${google.sheets.service-account-json}") private val json: Resource,
        @Value("\${gmail.oauth.client-id}")              private val clientId: String,
        @Value("\${gmail.oauth.client-secret}")          private val clientSecret: String,
        @Value("\${gmail.oauth.refresh-token}")          private val refreshToken: String,
        @Qualifier("googleGmailWebClient")               private val webClient: WebClient,

) {

    // volatile은 메인 메모리에만 저장 (멀티스레드에서 모두 이 값만 사용하도록)
    @Volatile private var cachedToken: String? = null
    @Volatile private var tokenExpiry: Instant = Instant.EPOCH
    private val tokenUri = "https://oauth2.googleapis.com/token" // gmail access token 발급을 위한 uri

    // Sheets API 읽기 스코프
    private val scopes = listOf("https://www.googleapis.com/auth/spreadsheets.readonly")

    fun getAccessTokenForGmail(): String {
        if (cachedToken == null || Instant.now().isAfter(tokenExpiry.minusSeconds(60))) {
            issueAccessToken()
        }
        return cachedToken!!
    }

    private fun issueAccessToken() {
        val resp = webClient.post()
                .uri(tokenUri)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue(
                        "grant_type=refresh_token" +
                                "&client_id=$clientId" +
                                "&client_secret=$clientSecret" +
                                "&refresh_token=$refreshToken"
                )
                .retrieve()
                .bodyToMono(Map::class.java)
                .block()!!

        val accessToken = resp["access_token"] as String
        val expiresIn   = (resp["expires_in"] as Number).toLong()
        cachedToken = accessToken
        tokenExpiry = Instant.now().plusSeconds(expiresIn)
    }

    fun getAccessTokenForSheet(): String {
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