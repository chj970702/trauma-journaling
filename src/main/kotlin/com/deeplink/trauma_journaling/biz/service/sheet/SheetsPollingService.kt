package com.deeplink.trauma_journaling.biz.service.sheet

import com.deeplink.trauma_journaling.biz.domain.SheetsValueResponse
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

    // 데모: 메모리 보관(운영에서는 Redis/DB 권장)
    @Volatile private var lastEtag: String? = null

    // TODO: 새벽 5시로 세팅
    @Scheduled(fixedDelayString = "\${google.sheets.poll-interval-ms:60000}")
    fun poll() {
        val token = tokenProvider.getAccessToken()

        googleWebClient.get()
            .uri { b ->
                // values.get 엔드포인트: v4
                // majorDimension=ROWS, valueRenderOption=UNFORMATTED_VALUE 등 옵션 필요 시 추가
                b.path("/v4/spreadsheets/{id}/values/{range}")
                    .queryParam("majorDimension", "ROWS")
                    .build(spreadsheetId, range)
            }
            .headers { h ->
                h.setBearerAuth(token)
                lastEtag?.let { h.set("If-None-Match", it) }
            }
            .exchangeToMono { resp ->
                when {
                    resp.statusCode().is2xxSuccessful -> {
                        // 200 OK → 본문 처리
                        val etag = resp.headers().asHttpHeaders().eTag
                        resp.bodyToMono(SheetsValueResponse::class.java)
                            .doOnNext { body ->
                                etag?.let { lastEtag = it }
                                handleSheetData(body) // ★ 핵심: 여기서 DB upsert 등 반영
                            }
                            .then(Mono.just(Unit))
                    }
                    resp.statusCode().value() == 304 -> {
                        // 변경 없음
                        log.debug("Sheets not modified (304).")
                        Mono.just(Unit)
                    }
                    else -> {
                        resp.bodyToMono(String::class.java).flatMap { err ->
                            log.warn("Sheets poll error: status={} body={}", resp.statusCode(), err)
                            Mono.just(Unit) // 실패시 다음 주기 재시도
                        }
                    }
                }
            }
            .onErrorResume { e ->
                log.error("Sheets poll failed", e)
                Mono.just(Unit)
            }
            .block() // 스케줄러 스레드에서 동기 블록 (원하면 비동기로 바꿔도 됨)
    }

    private fun handleSheetData(body: SheetsValueResponse) {
        // body.values 는 2차원 배열 형태(A1:F…)
        // [0]은 헤더 행으로 가정하고, 이후 행을 파싱해서 upsert
        if (body.values.isNullOrEmpty()) {
            log.error("No values in sheet.")
            return
        }
        val rows = body.values
        val header = rows.first().map { (it as? String)?.trim() ?: "" }
        val dataRows = rows.drop(1)

        // 예시: 컬럼명 매핑
        val col1 = header.indexOf("1")
        val col2 = header.indexOf("2")
        val col3 = header.indexOf("3")
        dataRows.forEach { r ->
            fun get(i: Int) = r.getOrNull(i)?.toString()?.trim().orEmpty()
            val col1 = get(col1)
            val col2 = get(col2)
            val col3 = get(col3)

            // TODO: 검증/파싱(LocalDate/LocalTime 변환) 후 DB upsert
            log.info("Row -> col1={}, col2={}, col3={}",
                col1, col2, col3)
        }
    }
}