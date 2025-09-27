package com.deeplink.trauma_journaling.config.graphql

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.graphql.server.WebGraphQlInterceptor
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes

/**
 *  GraphQL Interceptor
 *  요청마다 HttpSession을 GraphQL Context에 넣어서 resolver로 사용가능하도록
 */
@Configuration
class GraphqlContextConfig {
    @Bean
    fun httpSessionToGraphQLContext(): WebGraphQlInterceptor = WebGraphQlInterceptor { request, chain ->
        val attrs = RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes
        val session = attrs?.request?.getSession(true)
        val userSeq = (session?.getAttribute("USER_SEQ") as? Number)?.toInt()

        request.configureExecutionInput { _, builder ->
            builder.graphQLContext { ctx ->
                if (session != null) ctx.put("session", session)
                if (userSeq != null) ctx.put("userSeq", userSeq)
            }.build()
        }
        chain.next(request)
    }
}