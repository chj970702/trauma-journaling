package com.deeplink.trauma_journaling.biz.controller.gmail

import com.deeplink.trauma_journaling.common.logger
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
class GmailCallBackCTR {

    private val log = logger()

    data class PushPayload(val message: Message?) {
        data class Message(
                val data: String?,                          // base64 인코딩된 본문
                val messageId: String?,
                val attributes: Map<String, String>? = null // 보통 비어있음
        )
    }

    /**
     *  GCP Pub/Sub로 gmail 변동 subscribe
     */
    @PostMapping("/callback/gmail")
    fun subscribeTopic(@RequestHeader("Authorization") authHeader: String?,
                       @RequestBody payload: PushPayload
    ): ResponseEntity<Void> {
        val raw = payload.message?.data
                ?.let { Base64.getDecoder().decode(it) }
                ?.toString(Charsets.UTF_8)
        log.info(">> Authorization: {}",      authHeader)
        log.info(">> Pub/Sub messageId = {}", payload.message?.messageId)
        log.info(">> Pub/Sub attrs     = {}", payload.message?.attributes)
        log.info(">> Pub/Sub dataRaw   = {}", raw)

        return ResponseEntity.ok().build()
    }

}