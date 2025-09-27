package com.deeplink.trauma_journaling.biz.service.gmail

import com.deeplink.trauma_journaling.config.google.GoogleTokenProvider
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient

@Service
class GmailWatchSVC(
        @Qualifier("googleGmailWebClient") private val webClient: WebClient,
        @Value("\${gmail.watch.topic}")    private val topicName: String,
        private val tokenProvider: GoogleTokenProvider
) {
    data class WatchReq(val topicName: String, val labelIds: List<String> = listOf("INBOX"))
    data class WatchRes(val historyId: Long?, val expiration: Long?) // historyId: 현재 기준 메일함 히스토리 ID, expiration: watch 구독 만료 시간

    fun startWatch(): WatchRes {
        val token = tokenProvider.getAccessTokenForGmail()
        return webClient.post()
                .uri("/gmail/v1/users/me/watch")
                .header(HttpHeaders.AUTHORIZATION, "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(WatchReq(topicName = topicName))
                .retrieve()
                .bodyToMono(WatchRes::class.java)
                .block()!!
    }

    fun stopWatch() {
        val token = tokenProvider.getAccessTokenForGmail()
        webClient.post()
                .uri("/gmail/v1/users/me/stop")
                .header(HttpHeaders.AUTHORIZATION, "Bearer $token")
                .retrieve()
                .toBodilessEntity()
                .block()
    }
}