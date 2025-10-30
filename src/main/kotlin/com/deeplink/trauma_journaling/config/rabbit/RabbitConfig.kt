package com.deeplink.trauma_journaling.config.rabbit

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.amqp.core.*
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory
import org.springframework.amqp.rabbit.connection.ConnectionFactory
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RabbitConfig(
        @Value("\${mq.exchange}")   private val exchange: String,   // 메인 exchange
        @Value("\${mq.routingKey}") private val routingKey: String, // 메인 라우팅키
        @Value("\${mq.queue}")      private val queue: String,      // 메인 큐 이름
        @Value("\${mq.dlq}")        private val dlq: String,        // DLQ 이름
        @Value("\${mq.dlx.exchange}")       private val dlxExchange: String,    // DLX exchange 이름
        @Value("\${mq.dlx.routingKey}")     private val dlxRoutingKey: String,  // DLX 라우팅키
        @Value("\${mq.retry.exchange}")     private val retryExchange: String   // 재시도용 exchange 이름
) {
    private val retryBackOff = listOf(
        Pair(10000, "retry.10s"),
        Pair(30000, "retry.30s")
    )

    @Bean fun messageConverter(objectMapper: ObjectMapper) = Jackson2JsonMessageConverter(objectMapper)

    // Exchange
    @Bean fun llmExchange(): DirectExchange = DirectExchange(exchange, true, false)
    @Bean fun deadLetterExchange(): DirectExchange = DirectExchange(dlxExchange, true, false)
    @Bean fun retryExchange(): DirectExchange = DirectExchange(retryExchange, true, false)

    // Main Queue (-> DLX)
    @Bean
    fun jobQueue(): Queue = QueueBuilder.durable(queue)
            .withArgument("x-dead-letter-exchange",    dlxExchange)
            .withArgument("x-dead-letter-routing-key", dlxRoutingKey)
            .build()

    // DLQ
    @Bean fun dlq(): Queue = QueueBuilder.durable(dlq).build()

    // Binding
    @Bean fun bindJob(): Binding = BindingBuilder.bind(jobQueue()).to(llmExchange()).with(routingKey)
    @Bean fun bindDlq(): Binding = BindingBuilder.bind(dlq()).to(deadLetterExchange()).with(dlxRoutingKey)

    // 재시도 큐 생성 + exchange를 통해 바인딩까지
    @Bean
    fun retryDeclarables(): Declarables {
        val queues = retryBackOff.map { (ttl, key) ->
            QueueBuilder.durable("${queue}.retry.${ttl}")
                .withArgument("x-message-ttl", ttl)
                // TTL만료 → 메인으로 dead-letter 처리
                .withArgument("x-dead-letter-exchange", exchange)
                .withArgument("x-dead-letter-routing-key", routingKey)
                .build()
        }
        val bindings = retryBackOff.map { (_, key) ->
            BindingBuilder.bind(queues[retryBackOff.indexOfFirst { it.second == key }])
                .to(retryExchange()).with(key)
        }
        return Declarables(queues + bindings)
    }

    @Bean
    fun manualAckFactory(
            cf: ConnectionFactory,
            mc: Jackson2JsonMessageConverter): SimpleRabbitListenerContainerFactory {
        return SimpleRabbitListenerContainerFactory().apply {
            setConnectionFactory(cf)
            setMessageConverter(mc)
            setRecoveryInterval(1000*20)                    // 브로커 연결 재시도 간격
            setMissingQueuesFatal(false)                    // 큐 없다고 리스너 죽지 말고 재시도
            setFailedDeclarationRetryInterval(1000 * 10)    // 선언 실패 재시도 간격
            setMismatchedQueuesFatal(false)                 // 바인딩/특성 불일치에도 죽지 않게
            setAcknowledgeMode(AcknowledgeMode.MANUAL)      // ack/nack/reject를 코드상에서 직접 호출
            setConcurrentConsumers(3)       // 일하는 컨슈머 스레드 수
            setMaxConcurrentConsumers(6)    // 최대 컨슈머 스레드수 (부하에 따라 이 값까지 자동 증가)
            setPrefetchCount(1)             // 각 스레드가 잡아두는 메시지 수, n>=2 일때 각 스레드가 여러건의 LLM 호출을 병렬로 시작
        }
    }
}