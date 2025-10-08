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
import com.deeplink.trauma_journaling.biz.service.csv.CsvSVC
import com.deeplink.trauma_journaling.biz.service.slack.SlackSVC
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
        private val csvSVC        : CsvSVC,
        private val slackSVC      : SlackSVC,
        @Value("\${mq.exchange}")   private val exchange: String,
        @Value("\${mq.routingKey}") private val routingKey: String,
) {
    private val log = logger()

    @Transactional
    @RabbitListener(queues = ["\${mq.queue}"], containerFactory = "manualAckFactory")
    fun onMessage(message: Message,
                  channel: Channel,
                  @Header(AmqpHeaders.DELIVERY_TAG) tag: Long) {
        val llmJob  = converter.fromMessage(message) as LLMJob   // 역직렬화 과정 (문제있으면 DLQ로 보낼처리 필요)
        val jobId   = llmJob.jobId
        val batchId = message.messageProperties.headers["x-batch-id"] as String
        val attempt = message.messageProperties.headers["x-attempt"] as Int
        val maxAttempt = message.messageProperties.headers["x-max-attempt"] as Int

        // 실행중으로 바꿔주면서 row에 락을 걸어 다른 스레드에서는 대기를 시킴
        // queue 상태 아니면 이미 다른 스레드에서 실행중이라 판단하고 메시지 소비 처리 (race condition 방어)
        if (jobDAO.updateRunning(jobId, RUNNING) == 0) {
            channel.basicAck(tag, false)
            return
        }

        try {
            val result  = llmClient.infer(jobId, llmJob.prompt)

            jobDAO.update(RabbitJobVO(jobId, SUCCESS, attempt, maxAttempt)) // 성공 시 상태 변경
            thoughtDAO.insert(ThoughtVO(                                    // 생각거리 저장
                    batchId,
                    jobId,
                    llmJob.userSeq,
                    llmJob.topicSeq,
                    result.html,
                    result.question,
                    result.model,
                    result.latency))

            val finished = batchDAO.incSuccessAndCheckComplete(batchId)
            doWhenAllMsgConsumed(batchId, finished)

            channel.basicAck(tag, false)    // 현재 메시지 정상 소비 처리
        } catch (e: RuntimeException) {     // LLM 서버 문제 or 네트워크 오류 or DB 작업 오류, DLX/DLQ 아님 (수동 재시도)
            if (attempt < maxAttempt) {
                log.warn("Job {} runtime error: {} → retry {}/{}", jobId, e.message, attempt, maxAttempt)
                jobDAO.update(RabbitJobVO(jobId, QUEUE, attempt+1, maxAttempt))
                // backoff (전략 변경 필요)
                Thread.sleep(1000L * attempt)   // 너무 빨리 같은 메시지를 재시도하면 의미 없으니 queue 전달을 늦추는 역할
                message.messageProperties.headers["x-attempt"] = attempt + 1
                rabbitTemplate.send(
                        message.messageProperties.receivedExchange ?: exchange,
                        message.messageProperties.receivedRoutingKey ?: routingKey,
                        message
                )
                channel.basicAck(tag, false)
            } else {    // DLX/DLQ
                log.error("Job {} exceeded retries → DLQ", jobId)
                jobDAO.update(RabbitJobVO(jobId, FAILED, attempt, maxAttempt, e.message))
                val finished = batchDAO.incFailAndCheckComplete(batchId)
                doWhenAllMsgConsumed(batchId, finished)

                channel.basicReject(tag, false) // false는 메시지를 큐에 다시 넣지 않고 완전히 제거. DLX 설정있으면 DLX로 라우팅되서 DLQ로
            }
        } catch (e: Exception) {    // 나머지 예외 (LLM 에러 등등)
            log.error("Job {} non-retryable error → DLQ", jobId, e)
            jobDAO.update(RabbitJobVO(jobId, FAILED, attempt, maxAttempt, e.message))
            val finished = batchDAO.incFailAndCheckComplete(batchId)
            doWhenAllMsgConsumed(batchId, finished)

            channel.basicReject(tag, false)
        }
    }

    /** batch 완료 처리후 생각거리 csv 생성하여 slack 발송 **/
    private fun doWhenAllMsgConsumed(batchId: String, finished: Boolean) {
        if (!finished) return

        batchDAO.updateDone(batchId, BatchVO.Status.DONE)

        val result  = batchDAO.getResult(batchId)
        val csvFile = csvSVC.generateThoughtCSV(batchId)
        val isExportDone = slackSVC.uploadExportFile(batchId, csvFile, result)
        if (isExportDone) {
            batchDAO.updateNotifyStatus(batchId)
        }
    }
}