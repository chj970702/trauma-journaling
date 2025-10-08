package com.deeplink.trauma_journaling.biz.controller.slack

import com.deeplink.trauma_journaling.biz.service.slack.SlackSVC
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/slack")
class SlackCTR(
        private val slackSVC: SlackSVC
) {
    data class SlackEventEnvelope(val type: String?, val challenge: String?, val event: Map<String, Any>?)

    @PostMapping("/events")
    fun events(@RequestBody body: SlackEventEnvelope): ResponseEntity<String> {
        // URL Verification
        if (body.type == "url_verification") return ResponseEntity.ok(body.challenge)

        val event = body.event ?: emptyMap()
        val eventType = event["type"] as? String ?: ""
        if (eventType == "file_shared") {
            val fileId = (event["file_id"] ?: event["file"] ?: "") as String
            slackSVC.handleFileShared(fileId)
        }
        return ResponseEntity.ok("ok")
    }
}