package com.deeplink.trauma_journaling.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.ExchangeStrategies
import org.springframework.web.reactive.function.client.WebClient

@Configuration
class WebClientConfig {
    @Bean
    fun googleWebClient(): WebClient =
        WebClient.builder()
            .baseUrl("https://sheets.googleapis.com")
            .exchangeStrategies(
                ExchangeStrategies.builder()
                    .codecs { it.defaultCodecs().maxInMemorySize(10 * 1024 * 1024) } // 필요시 버퍼 늘림
                    .build()
            )
            .build()
}