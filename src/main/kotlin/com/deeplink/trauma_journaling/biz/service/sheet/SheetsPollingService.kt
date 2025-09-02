package com.deeplink.trauma_journaling.biz.service.sheet

import com.deeplink.trauma_journaling.biz.dto.SheetValueResponse
import com.deeplink.trauma_journaling.config.GoogleTokenProvider
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono

@Service
class SheetsPollingService(
    private val googleWebClient: WebClient,
    private val tokenProvider: GoogleTokenProvider,
    @Value("\${google.sheets.spreadsheet-id}") private val spreadsheetId: String,
    @Value("\${google.sheets.range}") private val range: String
) {

    private val log = LoggerFactory.getLogger(javaClass)

    // TODO: 새벽 5시로 세팅
    @Scheduled(cron = "0 * * * * *")
    fun poll() {
        val token = tokenProvider.getAccessToken()

        googleWebClient.get()
            .uri { b ->
                b.path("/v4/spreadsheets/{id}/values/{range}")
                    .queryParam("majorDimension", "ROWS")
                    .build(spreadsheetId, range)
            }
            .headers { h -> h.setBearerAuth(token) }
            .retrieve()
            .onStatus({ !it.is2xxSuccessful }) { resp ->
                resp.bodyToMono(String::class.java)
                        .defaultIfEmpty("")
                        .flatMap { body ->
                            log.warn("Sheets poll error: status={} body={}", resp.statusCode(), body)
                            Mono.error(RuntimeException("Sheets poll failed: ${resp.statusCode()}"))
                        }
            }
            .bodyToMono(SheetValueResponse::class.java)
            .doOnNext { body -> handleSheetData(body) }
            .doOnError { e -> log.error("Sheets poll failed", e) }
            .onErrorResume { Mono.empty() }
            .block()
    }

    private fun handleSheetData(body: SheetValueResponse) {
        if (body.values.isNullOrEmpty()) {
            log.error("No values in sheet.")
            return
        }
        val rows     = body.values
        val header   = rows.first().map { (it as? String)?.trim() ?: "" }
        val dataRows = rows.drop(1)

        val startDate = header.indexOf("시작일")
        val endDate   = header.indexOf("종료일")
        val topic     = header.indexOf("주제")

        dataRows.forEach { r ->
            fun get(i: Int) = r.getOrNull(i)?.toString()?.trim().orEmpty()
            val startDate = get(startDate)
            val endDate   = get(endDate)
            val topic     = get(topic)

            // TODO: 검증/파싱(LocalDate/LocalTime 변환) 후 DB upsert
            log.info("Row -> startDate={}, endDate={}, topic={}",
                    startDate, endDate, topic)
        }
    }
}