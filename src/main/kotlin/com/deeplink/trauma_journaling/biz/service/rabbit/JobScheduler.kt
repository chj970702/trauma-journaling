package com.deeplink.trauma_journaling.biz.service.rabbit

import com.deeplink.trauma_journaling.biz.dao.rabbit.BatchDAO
import com.deeplink.trauma_journaling.biz.dao.rabbit.RabbitJobDAO
import com.deeplink.trauma_journaling.biz.dao.writing.WritingDAO
import com.deeplink.trauma_journaling.biz.domain.rabbit.BatchVO
import com.deeplink.trauma_journaling.biz.domain.rabbit.RabbitJobVO
import com.deeplink.trauma_journaling.biz.dto.rabbit.LLMJob
import com.deeplink.trauma_journaling.biz.toplevel.buildForUserTopic
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager
import java.util.*

@Component
class JobScheduler(
        private val rabbitTemplate: RabbitTemplate,
        private val writingDAO    : WritingDAO,
        private val batchDAO      : BatchDAO,
        private val jobDAO        : RabbitJobDAO,
        @Value("\${mq.exchange}")   private val exchange: String,
        @Value("\${mq.routingKey}") private val routingKey: String
) {

    private val maxAttempt = 3 // 최대 시도 횟수
    /**
     *  생각거리 도출
     *  스케쥴러는 프로젝트/사용자별 글 가져와서 프롬프트만 지정해주고 메시지를 큐에 전달까지만 함
     *  -> Producer 역할
     */
    // TODO: outbox 패턴 도입
    @Scheduled(cron = "0 14 22 * * *")
    @Transactional
    fun produce() {
        val writing = writingDAO.getLatestUpTo4PerUserTopic()
        val groups  = writing.groupBy { Pair(it.userSeq, it.topicSeq) }
        val batchId = UUID.randomUUID().toString()
        val jobs    = mutableListOf<LLMJob>()

        batchDAO.insert(BatchVO(batchId, groups.size))

        groups.forEach { (key, list) ->
            val (userSeq, topicSeq) = key
            val contents = list.map { it.content }
            val prompt   = buildForUserTopic(contents)
            val jobId    = UUID.randomUUID().toString()
            val job      = LLMJob(prompt, userSeq, topicSeq, jobId)
            jobDAO.insert(RabbitJobVO(jobId, RabbitJobVO.Status.QUEUE, 1, maxAttempt))
            jobs += job

//            // 메시지를 Queue에 전달
//            rabbitTemplate.convertAndSend(exchange, routingKey, job) { message ->
//                message.messageProperties.messageId = jobId
//                message.messageProperties.headers["x-batch-id"] = batchId
//                message.messageProperties.headers["x-attempt"] = 1
//                message.messageProperties.headers["x-max-attempt"] = maxAttempt
//                message
//            }
        }
        TransactionSynchronizationManager.registerSynchronization(object : TransactionSynchronization {
            override fun afterCommit() {
                jobs.forEach { job ->
                    rabbitTemplate.convertAndSend(exchange, routingKey, job) { message ->
                        message.messageProperties.messageId = job.jobId
                        message.messageProperties.headers["x-batch-id"] = batchId
                        message.messageProperties.headers["x-attempt"] = 1
                        message.messageProperties.headers["x-max-attempt"] = maxAttempt
                        message
                    }
                }
            }
        })
    }
}