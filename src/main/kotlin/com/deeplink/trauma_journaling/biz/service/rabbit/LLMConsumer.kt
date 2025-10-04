package com.deeplink.trauma_journaling.biz.service.rabbit

import com.deeplink.trauma_journaling.biz.dao.rabbit.BatchDAO
import com.deeplink.trauma_journaling.biz.dao.rabbit.RabbitJobDAO
import com.deeplink.trauma_journaling.biz.dao.thought.ThoughtDAO
import com.deeplink.trauma_journaling.biz.domain.rabbit.BatchVO
import com.deeplink.trauma_journaling.biz.domain.rabbit.RabbitJobVO
import com.deeplink.trauma_journaling.biz.dto.rabbit.LLMJob
import com.deeplink.trauma_journaling.common.logger
import com.deeplink.trauma_journaling.biz.domain.rabbit.RabbitJobVO.Status.*
import com.deeplink.trauma_journaling.biz.domain.thought.ThoughtVO
import com.rabbitmq.client.Channel
import org.springframework.amqp.core.Message
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.amqp.support.AmqpHeaders
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter
import org.springframework.beans.factory.annotation.Value
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class LLMConsumer(
        private val rabbitTemplate: RabbitTemplate,
        private val llmClient     : LLMClient,
        private val jobDAO        : RabbitJobDAO,
        private val thoughtDAO    : ThoughtDAO,
        private val batchDAO      : BatchDAO,
        private val converter     : Jackson2JsonMessageConverter,
        @Value("\${mq.exchange}")   private val exchange: String,
        @Value("\${mq.routingKey}") private val routingKey: String,
) {
    private val log = logger()
    private val maxAttempts = 3 // 최대 시도 횟수

    @Transactional
    @RabbitListener(queues = ["\${mq.queue}"], containerFactory = "manualAckFactory")
    fun onMessage(message: Message,
                  channel: Channel,
                  @Header(AmqpHeaders.DELIVERY_TAG) tag: Long) {
        val llmJob  = converter.fromMessage(message) as LLMJob   // 역직렬화 과정 (문제있으면 DLQ로 보낼처리 필요)
        val jobId   = llmJob.jobId
        val attempt = message.messageProperties.headers["x-attempt"] as Int
        val batchId = message.messageProperties.headers["x-batch-id"] as String

        try {
            val result  = llmClient.infer(jobId, llmJob.prompt)
            val job     = RabbitJobVO(jobId, SUCCESS, attempt, maxAttempts, null)
            val thought = ThoughtVO(job.jobId, 0, 0, result.html, result.question, result.model, result.latency)

            jobDAO.insert(job)
            thoughtDAO.insert(thought)

            val finished = batchDAO.incSuccessAndCheckComplete(batchId)
            if (finished) {
                batchDAO.updateWhenComplete(batchId, BatchVO.Status.DONE)
                // TODO: slack 발송
            }

            channel.basicAck(tag, false)    // 현재 메시지 정상 소비 처리
        } catch (e: RuntimeException) {     // LLM 서버 문제 or 네트워크 오류 or DB 작업 오류, DLX/DLQ 아님 (수동 재시도)
            if (attempt <= maxAttempts) {
                log.warn("Job {} runtime error: {} → retry {}/{}", jobId, e.message, attempt, maxAttempts)
                // backoff (전략 변경 필요)
                Thread.sleep(1000L * attempt)   // 너무 빨리 같은 메시지를 재시도하면 의미 없으니 queue 전달을 늦추는 역할
                message.messageProperties.headers["x-attempt"] = attempt + 1
                rabbitTemplate.send(
                        message.messageProperties.receivedExchange ?: exchange,
                        message.messageProperties.receivedRoutingKey ?: routingKey,
                        message
                )
                channel.basicAck(tag, false) // 현재 메시지는 정상 소비 처리
            } else {    // DLX/DLQ
                // TODO: 실패 배치에 담아야함
                log.error("Job {} exceeded retries → DLQ", jobId)
                markFailed(jobId, attempt, e.message)
                channel.basicReject(tag, false) // false는 메시지를 큐에 다시 넣지 않고 완전히 제거. DLX 설정있으면 DLX로 라우팅되서 DLQ로
              }
        } catch (e: Exception) {    // checked exception 터졌을 때, 사실 내가 checked 안해줬으면 발생할 일 없음
            // TODO: 실패 배치에 담아야함
            log.error("Job {} non-retryable error → DLQ", jobId, e)
            markFailed(jobId, attempt, e.message)
            channel.basicReject(tag, false)
        }
    }

    private fun markFailed(jobId: String, attempt: Int, errorMsg: String?) {
        val job = RabbitJobVO(jobId, FAILED, attempt, maxAttempts, errorMsg)

        jobDAO.insert(job)
    }
}