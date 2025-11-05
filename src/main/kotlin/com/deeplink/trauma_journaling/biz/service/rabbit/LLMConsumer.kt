package com.deeplink.trauma_journaling.biz.service.rabbit

import com.deeplink.trauma_journaling.biz.dao.rabbit.BatchDAO
import com.deeplink.trauma_journaling.biz.dao.rabbit.RabbitJobDAO
import com.deeplink.trauma_journaling.biz.dao.thought.ThoughtDAO
import com.deeplink.trauma_journaling.biz.domain.rabbit.BatchVO
import com.deeplink.trauma_journaling.biz.domain.rabbit.RabbitJobVO
import com.deeplink.trauma_journaling.biz.domain.rabbit.RabbitJobVO.Status.*
import com.deeplink.trauma_journaling.biz.domain.thought.ThoughtVO
import com.deeplink.trauma_journaling.biz.dto.rabbit.LLMJob
import com.deeplink.trauma_journaling.biz.service.csv.CsvSVC
import com.deeplink.trauma_journaling.biz.service.slack.SlackSVC
import com.deeplink.trauma_journaling.common.logger
import com.deeplink.trauma_journaling.exception.rabbit.RetryableException
import com.rabbitmq.client.Channel
import org.springframework.amqp.core.DirectExchange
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
    private val llmClient: LLMClient,
    private val jobDAO: RabbitJobDAO,
    private val thoughtDAO: ThoughtDAO,
    private val batchDAO: BatchDAO,
    private val converter: Jackson2JsonMessageConverter,
    private val csvSVC: CsvSVC,
    private val slackSVC: SlackSVC,
    private val retryExchange: DirectExchange,
    @Value("\${mq.exchange}") private val exchange: String,
    @Value("\${mq.routingKey}") private val routingKey: String,
) {
    private val log = logger()

    @Transactional(rollbackFor = [Exception::class])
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
            thoughtDAO.insert(ThoughtVO(                                            // 생각거리 저장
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
        } catch (e: RetryableException) {     // LLM 호출 문제 or 네트워크 오류, DLQ 아닌 재시도
            if (attempt < maxAttempt) {
                log.warn("Job {} runtime error: {} → retry {}/{}", jobId, e.message, attempt, maxAttempt)
                jobDAO.update(RabbitJobVO(jobId, QUEUE, attempt+1, maxAttempt))
                message.messageProperties.headers["x-attempt"] = attempt + 1

                // attempt 기반 backOff 설정
                val nextRoutingKey = when (attempt) {
                    1    -> "retry.10s"
                    2    -> "retry.30s"
                    else -> "retry.30s"
                }

                // 재시도 큐로 적재 (TTL 만료 후 원본 큐 귀환)
                rabbitTemplate.send(
                    retryExchange.name,
                    nextRoutingKey,
                    message
                )
                log.warn("재시도 큐로 적재 완료");
                channel.basicAck(tag, false)
            } else {    // DLX/DLQ
                log.error("Job {} exceeded retries → DLQ", jobId)
                jobDAO.update(RabbitJobVO(jobId, FAILED, attempt, maxAttempt, e.message))
                val finished = batchDAO.incFailAndCheckComplete(batchId)
                doWhenAllMsgConsumed(batchId, finished)

                channel.basicNack(tag, false, false) // 단건 + 메시지를 원본 큐에 다시 넣지 않고 DLQ로
            }
        } catch (e: Exception) {    // 나머지 예외 DLQ
            log.error("Job {} non-retryable error → DLQ", jobId, e)
            jobDAO.update(RabbitJobVO(jobId, FAILED, attempt, maxAttempt, e.message))
            val finished = batchDAO.incFailAndCheckComplete(batchId)
            doWhenAllMsgConsumed(batchId, finished)

            channel.basicNack(tag, false, false)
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