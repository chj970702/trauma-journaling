package com.deeplink.trauma_journaling.config

import com.deeplink.trauma_journaling.biz.service.user.CustomOAuth2UserSVC
import com.deeplink.trauma_journaling.biz.service.user.LoginSVC
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SecurityConfig(
        private val customOAuth2UserSVC: CustomOAuth2UserSVC,
        private val loginSVC: LoginSVC
) {
    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain =
        http
            .csrf { csrf ->
                csrf.ignoringRequestMatchers("/graphql")
            }   // gql 요청만 예외처리해서 csrf 검사 안하도록
            .formLogin { it.disable() } // 폼 로그인 미사용
            .authorizeHttpRequests {
                it.requestMatchers("/", "/me", "/oauth2/**").permitAll()
                it.requestMatchers(HttpMethod.POST, "/sign-up").permitAll()
                it.requestMatchers("/playground").permitAll()
                it.requestMatchers("/graphiql").permitAll()
                it.requestMatchers("/graphql").permitAll()
                it.anyRequest().authenticated()
            }
            .oauth2Login { oauth ->
                oauth.userInfoEndpoint { endpoint -> endpoint.userService (customOAuth2UserSVC) }
                oauth.successHandler {req, res, auth ->
                    val token = auth as OAuth2AuthenticationToken
                    val user  = auth.principal as OAuth2User
                    val regId = token.authorizedClientRegistrationId;

                    val response = loginSVC.save(regId, user);

                    // TODO: email값으로 jwt 작업 필요 (cookie내부) || Session 저장
                    val jwt = "123"
                    res.status      = 200;
                    res.contentType = "application/json;charset=UTF-8"
                    res.writer.write(response)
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