package com.deeplink.trauma_journaling.biz.service.sheet

import com.deeplink.trauma_journaling.biz.dto.response.sheet.SheetValueResponse
import com.deeplink.trauma_journaling.biz.service.writing.WritingTopicSVC
import com.deeplink.trauma_journaling.common.logger
import com.deeplink.trauma_journaling.config.GoogleTokenProvider
import com.deeplink.trauma_journaling.exception.AppException
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.util.*

@Service
class SheetsPollingSVC(
        private val tokenProvider: GoogleTokenProvider,
        private val writingTopicSVC: WritingTopicSVC,
        @Qualifier("googleSheetsWebClient")        private val webClient: WebClient,
        @Value("\${google.sheets.spreadsheet-id}") private val spreadsheetId: String,
        @Value("\${google.sheets.range}")          private val range: String
) {

    private val log = logger()
    private val formatter: DateTimeFormatter = DateTimeFormatterBuilder()
        .appendPattern("yyyy.MM.dd")
        .optionalStart().appendLiteral('.').optionalEnd()
        .toFormatter(Locale.KOREA)
    private fun parseLocalDate(raw: String): LocalDate {
        val s = raw.trim()
        if (s.isBlank()) throw AppException("날짜 데이터가 없습니다.")
        return LocalDate.parse(s, formatter)
    }

    @Scheduled(cron = "0 13 21 * * *")
    fun poll() {
        val token = tokenProvider.getAccessTokenForSheet()

        webClient.get()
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
        val capacity  = header.indexOf("모집 인원")
        val command   = header.indexOf("글쓰기 지령")

        dataRows.forEachIndexed { idx, r ->
            fun get(i: Int) = r.getOrNull(i)?.toString()?.trim().orEmpty()
            val baseStart   = parseLocalDate(get(startDate))
            val baseEnd     = parseLocalDate(get(endDate))
            val topic       = get(topic)
            val rowNo       = idx + 1   // 1번부터 시작
            val capacity    = get(capacity).toIntOrNull() ?: 0
            val command     = get(command)

            val startDate:Date = baseStart.atTime(18, 0)
                    .atZone(ZoneId.of("Asia/Seoul")).toInstant().let { Date.from(it) }
            val endDate:Date   = baseEnd.plusDays(1).atTime(13, 0)
                    .atZone(ZoneId.of("Asia/Seoul")).toInstant().let { Date.from(it) }

            writingTopicSVC.upsertFromSheet(rowNo, topic, startDate, endDate, capacity, command)
        }
    }
}