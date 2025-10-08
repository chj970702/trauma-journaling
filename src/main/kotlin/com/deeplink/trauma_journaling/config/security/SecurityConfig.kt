package com.deeplink.trauma_journaling.config.security

import com.deeplink.trauma_journaling.biz.service.user.CustomOAuth2UserSVC
import com.deeplink.trauma_journaling.biz.service.user.UserSVC
import com.deeplink.trauma_journaling.common.logger
import org.springframework.beans.factory.annotation.Value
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
        private val userSVC: UserSVC,
        @Value("\${front.url.success}") private val successRedirectUrl: String,
        @Value("\${front.url.fail}")    private val failRedirectUrl: String
)
{
    private val log = logger()

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain =
        http
            .csrf { csrf ->
                csrf.ignoringRequestMatchers("/graphql", "/callback/gmail", "/slack/events")
            }   // 예외로 csrf 검사 안하도록
            .formLogin { it.disable() } // 폼 로그인 미사용
            .authorizeHttpRequests {
                it.requestMatchers("/", "/oauth2/**").permitAll()
                it.requestMatchers("/graphiql", "/graphql").permitAll()
                it.requestMatchers("/callback/gmail").permitAll()
                it.requestMatchers("/slack/events").permitAll()
                it.anyRequest().authenticated()
            }
            .oauth2Login { oauth ->
                oauth.userInfoEndpoint { endpoint -> endpoint.userService (customOAuth2UserSVC) }
                oauth.successHandler {req, res, auth ->
                    val token = auth as OAuth2AuthenticationToken
                    val user  = auth.principal as OAuth2User
                    val regId = token.authorizedClientRegistrationId;

                    val userSeq = userSVC.signUpBySocial(regId, user);

                    if (userSeq > 0) {
                        val session = req.session
                        session.setAttribute("USER_SEQ", userSeq)
                        res.sendRedirect(successRedirectUrl)
                    }
                    else res.sendRedirect(failRedirectUrl)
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