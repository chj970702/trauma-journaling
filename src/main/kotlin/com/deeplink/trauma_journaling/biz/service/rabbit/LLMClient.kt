package com.deeplink.trauma_journaling.biz.service.rabbit

import com.deeplink.trauma_journaling.biz.dto.rabbit.LLMJobResult
import com.deeplink.trauma_journaling.exception.rabbit.NonRetryableException
import com.deeplink.trauma_journaling.exception.rabbit.RetryableException
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.io.IOException
import java.util.concurrent.TimeUnit

@Component
class LLMClient(
        @Value("\${gpt.api.key}") private val apiKey: String,

) {
    private val mapper  = jacksonObjectMapper()
    private val http    = OkHttpClient.Builder()
            .callTimeout(20, TimeUnit.SECONDS)      // TCP 연결
            .writeTimeout(20, TimeUnit.SECONDS)     // 요청 바디 쓰기
            .readTimeout(50, TimeUnit.SECONDS)      // 응답 바디/헤더 읽기
            .callTimeout(120, TimeUnit.SECONDS)     // 전체 호출 상한
            .retryOnConnectionFailure(true)
            .protocols(listOf(Protocol.HTTP_2, Protocol.HTTP_1_1))  // 서버가 HTTP2 지원하면 연결, 지원안하면 HTTP1.1로
            .build()
    private val model: String = "gpt-4.1-mini"

    fun infer(jobId: String, prompt: String): LLMJobResult {
        val started  = System.nanoTime()
        try {
            val bodyJson = mapOf(
                "model" to model,
                "messages" to listOf(
                    mapOf("role" to "user", "content" to prompt)
                ),
                "temperature" to 0.7
            )
            val reqBody = mapper.writeValueAsString(bodyJson).toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("https://api.openai.com/v1/chat/completions")
                .header("Authorization", "Bearer $apiKey")
                .header("Content-Type", "application/json")
                .post(reqBody)
                .build()

            http.newCall(request).execute().use { resp ->
                val latency = (System.nanoTime() - started) / 1_000_000_000.0
                if (!resp.isSuccessful) {
                    val code = resp.code
                    val err = runCatching { resp.body?.string() }.getOrNull()
                    // 429: 너무 많은 요청 짧은 시간안에 (rate limit 초과)
                    // 500이상: LLM 서버 일시적 오류로 판단
                    if (code == 429 || code >= 500) {
                        throw RetryableException("OpenAI $code: $err")
                    } else {
                        throw NonRetryableException("OpenAI $code: $err")
                    }
                }
                val body     = resp.body?.string() ?: throw RetryableException("LLM response body empty")
                val root     = mapper.readTree(body)
                val content  = root["choices"]?.get(0)?.get("message")?.get("content")
                    ?: throw NonRetryableException("no content in response")
                val json     = mapper.readTree(content.asText())
                val html     = json["html"]?.asText()     ?: throw NonRetryableException("html missing")
                val question = json["question"]?.asText() ?: throw NonRetryableException("question missing")
                val result   = LLMJobResult(jobId, html, question, model, latency)

                return result
            }
        } catch (e: JsonProcessingException) {
            throw NonRetryableException("JSON parse error", e)
        } catch (e: IOException) {
            throw RetryableException("I/O error", e)
        }
    }
}