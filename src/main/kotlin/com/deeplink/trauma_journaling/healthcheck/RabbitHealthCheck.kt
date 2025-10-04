package com.deeplink.trauma_journaling.healthcheck

import com.deeplink.trauma_journaling.common.logger
import org.springframework.boot.actuate.health.*
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class RabbitHealthCheck(
        private val healthEndpoint: HealthEndpoint
) {
    private val log = logger()
    @EventListener(ApplicationReadyEvent::class)
    fun logBroker() {
        val component: HealthComponent? = try {
            healthEndpoint.healthForPath("rabbit")   // ← "rabbit" 인디케이터만 조회
        } catch (_: Exception) {
            null
        }

        val status = when (component) {
            is Health           -> component.status.code
            is CompositeHealth  -> component.status.code // 하위가 있어도 overall status 사용
            else                -> "UNKNOWN"
        }

        if (status == Status.UP.code) log.info("RabbitMQ health at startup: {}", status)
        else log.error("RabbitMQ health at startup: {}", status)

    }
}