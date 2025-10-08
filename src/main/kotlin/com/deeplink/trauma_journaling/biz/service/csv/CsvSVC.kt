package com.deeplink.trauma_journaling.biz.service.csv

import com.deeplink.trauma_journaling.biz.dao.thought.ThoughtDAO
import com.deeplink.trauma_journaling.biz.dao.writing.WritingDAO
import com.deeplink.trauma_journaling.biz.dto.thought.ThoughtCSVRow
import com.deeplink.trauma_journaling.common.logger
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import org.apache.commons.csv.CSVPrinter
import org.apache.commons.csv.CSVRecord
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class CsvSVC(
        @Value("\${app.export.tmpDir}") private val tmpDir: String,
        private val thoughtDAO: ThoughtDAO,
        private val writingDAO: WritingDAO
) {
    private val log   = logger()
    private val today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))

    fun generateThoughtCSV(batchId: String): File {
        val thoughts = thoughtDAO.getThoughtByBatch(batchId)
        val writings = writingDAO.getLatestUpTo4PerUserTopic()

        // CSV 데이터로 가공
        val rows = thoughts.map { t ->
            val contents = writings
                    .filter { it.userSeq == t.userSeq && it.topicSeq == t.topicSeq }
                    .map    { it.content }

            ThoughtCSVRow(
                    seq   = t.seq,
                    post1 = contents.getOrNull(0),
                    post2 = contents.getOrNull(1),
                    post3 = contents.getOrNull(2),
                    post4 = contents.getOrNull(3),
                    html = t.html,
                    question = t.question
            )
        }

        // CSV 파일 생성
        val dir    = File(tmpDir).apply { mkdirs() }
        val file   = File(dir, "생각거리_$today.csv")
        val format = CSVFormat.Builder.create()
                .setHeader("일련번호", "첫번째 글", "두번째 글", "세번째 글", "네번째 글", "생각거리", "질문")
                .setRecordSeparator("\r\n")  // 줄바꿈 CRLF 윈도우/엑셀 호환
                .build()

        file.outputStream().bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write("\uFEFF")  // UTF-8 BOM (엑셀 인코딩 깨짐 방지)

           CSVPrinter(writer, format).use { csv ->
               rows.forEach { r ->
                   csv.printRecord(
                           r.seq,
                           r.post1.orEmpty(),
                           r.post2.orEmpty(),
                           r.post3.orEmpty(),
                           r.post4.orEmpty(),
                           r.html.orEmpty(),
                           r.question.orEmpty()
                   )
               }
               csv.flush()
           }
        }

        return file
    }

    fun reviewCSV(csvBytes: ByteArray): Pair<Int, Int> {
        var upd = 0; var fail = 0
        val reader = csvBytes.inputStream().bufferedReader(Charsets.UTF_8)

        val format = CSVFormat.Builder.create()
                .setHeader(
                        "일련번호",
                        "첫번째 글",
                        "두번째 글",
                        "세번째 글",
                        "네번째 글",
                        "생각거리",
                        "질문"
                )
                .setSkipHeaderRecord(true) // 첫 줄 헤더 스킵
                .setTrim(true)             // trim 처리
                .build()

        CSVParser(reader, format).use { parser ->
            parser.forEach { r ->
                try {
                    val row = ThoughtCSVRow(
                            seq      = r.getOrThrow("일련번호").toInt(),
                            html     = r.getOrThrow("생각거리"),
                            question = r.getOrThrow("질문")
                    )
                    val changed = thoughtDAO.updateHtmlAndQuestion(row)
                    if (changed == 1) upd++
                } catch (e: Exception) {
                    log.error(e.message)
                    fail++
                }
            }
        }
        log.info("Thought review success")

        return Pair(upd, fail)
    }

    private fun CSVRecord.getOrThrow(name: String): String {
        if (!this.isMapped(name)) throw IllegalArgumentException("헤더 '$name'이 존재하지 않습니다.")
        val value = this.get(name)?.trim()
        if (value.isNullOrEmpty()) throw IllegalArgumentException("컬럼 '$name' 값이 비어 있습니다.")

        return value
    }
}