package com.deeplink.trauma_journaling.config

import com.deeplink.trauma_journaling.biz.service.user.CustomOAuth2UserSVC
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SecurityConfig(
        private val customOAuth2UserSVC: CustomOAuth2UserSVC
) {
    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain =
        http
            // API만 쓸 거면 CSRF 꺼도 됨(폼 없으면)
            .csrf { it.disable() }
            .authorizeHttpRequests {
                it.requestMatchers("/", "/oauth2/**").permitAll()
                it.anyRequest().authenticated()
            }
            .oauth2Login { oauth ->
                 oauth.userInfoEndpoint { endpoint ->
                     endpoint.userService (customOAuth2UserSVC)
                 }
                // CustomOAuth2UserSVC의 loadUser 이후
                oauth.successHandler {req, res, auth ->
                    val user  = auth.principal as org.springframework.security.oauth2.core.user.OAuth2User
                    val email = user.getAttribute<String>("email")!!    // non-null expression
                    // TODO: email값으로 jwt 작업 필요 (cookie내부)
                    val jwt = "123"
                    res.status      = 200;
                    res.contentType = "application/json;charset=UTF-8"
                    res.writer.write("""{"ok":true}""")
                }
                oauth.failureHandler {req, res, ex ->
                    res.status = 401
                    res.contentType = "application/json;charset=UTF-8"
                    res.writer.write("""{"error":"${ex.message}"}""")
                }
            }
            .logout {
                it.logoutSuccessUrl("/")
            }
            .build()

}