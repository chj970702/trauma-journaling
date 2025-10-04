package com.deeplink.trauma_journaling.biz.service.rabbit

import com.deeplink.trauma_journaling.biz.dao.writing.WritingDAO
import com.deeplink.trauma_journaling.biz.dto.rabbit.LLMJob
import com.deeplink.trauma_journaling.biz.toplevel.buildForUserTopic
import com.deeplink.trauma_journaling.common.logger
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.util.*

@Component
class JobScheduler(
        private val rabbitTemplate: RabbitTemplate,
        private val writingDAO:     WritingDAO,
        @Value("\${mq.exchange}")   private val exchange: String,
        @Value("\${mq.routingKey}") private val routingKey: String
) {
    /**
     *  생각거리 도출
     *  스케쥴러는 프로젝트/사용자별 글 가져와서 프롬프트만 지정해주고 메시지를 큐에 전달까지만 함
     *  -> Producer 역할
     */
    @Scheduled(cron = "0 * * * * *")
    fun produce() {
        val writing = writingDAO.getLatestUpTo4PerUserTopic()
        val groups  = writing.groupBy { Pair(it.userSeq, it.topicSeq) }

        groups.forEach { (key, list) ->
            val (userSeq, topicSeq) = key
            val contents = list.map { it.content }
            val prompt = buildForUserTopic(contents)
            val jobId = UUID.randomUUID().toString()
            val job   = LLMJob(prompt, userSeq, topicSeq, jobId)
            // 메시지를 Queue에 전달
            rabbitTemplate.convertAndSend(exchange, routingKey, job) { message ->
                message.messageProperties.messageId = jobId
                message.messageProperties.setHeader("x-attempt", 1)   // 시도 횟수
                message
            }
        }
    }
}