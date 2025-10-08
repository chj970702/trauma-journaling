package com.deeplink.trauma_journaling.biz.service.slack

import com.deeplink.trauma_journaling.biz.service.csv.CsvSVC
import com.deeplink.trauma_journaling.common.logger
import com.slack.api.Slack
import com.slack.api.methods.SlackApiException
import com.slack.api.methods.request.auth.AuthTestRequest
import com.slack.api.methods.request.chat.ChatPostMessageRequest
import com.slack.api.model.block.SectionBlock
import com.slack.api.model.block.composition.MarkdownTextObject
import okhttp3.OkHttpClient
import okhttp3.Request
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.io.File
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class SlackSVC(
        @Value("\${slack.botToken}") private val botToken: String,
        @Value("\${slack.channel}")  private val channel: String,
        private val csvSVC: CsvSVC
) {
    private val log   = logger()
    private val slack = Slack.getInstance()
    private val http  = OkHttpClient()
    private val today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    fun uploadExportFile(batchId: String, csvFile: File, result: Map<String, Int>): Boolean {
        try {
            // 파일 업로드
            slack.methods(botToken).filesUploadV2 { req ->
                req .channel(channel)
                        .filename(csvFile.name)
                        .file(csvFile)
                        .initialComment(
                                ":package: 생각거리 추론 완료 – *${today}*\n" +
                                        "✅ 성공: ${result["success"]}건\n" +
                                        "⚠️ 실패: ${result["fail"]}건"
                        )
            }
            // 알림 메시지
            val text = "*생각거리 도출 완료되었습니다.*\n" +
                    "Batch: `$batchId`\n" +
                    "총 ${result["success"]}건 검수 대상입니다.\n" +
                    "검수 완료 후, 같은 채널에 CSV를 업로드 해주세요."

            val msg = slack.methods(botToken).chatPostMessage { req ->
                req.channel(channel)
                        .text("생각거리 추론 완료")
                        .blocks(listOf(
                                SectionBlock.builder()
                                        .text(MarkdownTextObject.builder().text(text).build())
                                        .build()
                        ))
            }
            if (msg.isOk) {
                log.info("Slack export success")
                return true
            }
            else {
                log.error("Slack export failed: ok=false, error=${msg.error}, needed=${msg.needed}, provided=${msg.provided}")
                return false
            }
        } catch (e: SlackApiException) {
            log.error("SlackApiException: response=${e.response?.body}", e)
            return false
        } catch (e: IOException) {
            log.error("Slack IOException (network/timeout): ${e.message}", e)
            return false
        } catch (e: Exception) {
            log.error("Slack unknown exception: ${e.message}", e)
            return false
        }
    }

    @Transactional
    fun handleFileShared(fileId: String) {
        val filesInfo = slack.methods(botToken).filesInfo { it.file(fileId) }
        if (!filesInfo.isOk) {
            log.error("files.info fail: ${filesInfo.error}")
            return
        }
        val f = filesInfo.file ?: return

        /** 채널 필터: 이 파일이 우리 채널에 공유된 건지 확인 **/
        val sharedChannelIds = (f.channels ?: emptyList()) + (f.groups ?: emptyList())
        if (channel !in sharedChannelIds) {
            log.warn("skip: not our channel")
            return
        }

        /** 우리 봇이 올린 파일이면 무시(루프 방지) **/
        val auth = slack.methods(botToken).authTest(AuthTestRequest.builder().build())  // 봇 자기 자신
        if (auth.isOk && f.user == auth.userId) {
            log.warn("skip: uploaded by bot itself")
            return
        }

        /** CSV만 처리 (확장자 체크) **/
        if (!((f.filetype ?: "").equals("csv", ignoreCase = true) ||
            (f.name ?: "").endsWith(".csv", ignoreCase = true)))
        {
            log.warn("skip: not csv")
            return
        }

        /** 다운로드 **/
        val url = f.urlPrivateDownload ?: f.urlPrivate ?: return
        val csvBytes = downloadPrivate(url)

        /** 파싱 & 업데이트 **/
        val (updated, failed) = csvSVC.reviewCSV(csvBytes)

        // 6) 결과 보고
        val text = buildString {
            appendLine("*CSV 반영 결과*")
            appendLine("• 갱신: $updated 건")
            appendLine("• 실패: $failed 건")
        }
        val msgReq = ChatPostMessageRequest.builder()
                .channel(channel)
                .text("생각거리 검수 반영 결과")
                .mrkdwn(true)
                .blocks(
                        listOf(
                                SectionBlock.builder()
                                        .text(MarkdownTextObject.builder().text(text).build())
                                        .build()
                        )
                )
                .build()

        val msgResp = slack.methods(botToken).chatPostMessage(msgReq)

        if (!msgResp.isOk) {
            log.error("Slack message send failed: ${msgResp.error}")
        }
    }

    private fun downloadPrivate(url: String): ByteArray {
        val req = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $botToken")
                .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("download fail: ${resp.code}")
            return resp.body?.bytes() ?: ByteArray(0)
        }
    }
}