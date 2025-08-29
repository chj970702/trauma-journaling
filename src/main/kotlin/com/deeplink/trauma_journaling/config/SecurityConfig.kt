package com.deeplink.trauma_journaling.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SecurityConfig {
    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain =
        http
            // API만 쓸 거면 CSRF 꺼도 됨(폼 없으면)
            .csrf { it.disable() }
            .authorizeHttpRequests {
                it.requestMatchers("/", "/health", "/login", "/oauth2/**").permitAll()
                it.anyRequest().authenticated()
            }
            .oauth2Login {
                // /oauth2/authorization/google 로 시작 → 로그인 성공 시 /me 로 이동
                it.defaultSuccessUrl("/me", /* alwaysUse */ true)
            }
            .logout {
                it.logoutSuccessUrl("/")
            }
            .build()

}