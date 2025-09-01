package com.deeplink.trauma_journaling.exception

import graphql.GraphQLError
import graphql.GraphqlErrorBuilder
import graphql.schema.DataFetchingEnvironment
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler
import org.springframework.graphql.execution.ErrorType
import org.springframework.web.bind.annotation.ControllerAdvice

@ControllerAdvice
class GraphQlExceptionAdvice {

    @GraphQlExceptionHandler(AppException::class)
    fun handleAppException(e: AppException, env: DataFetchingEnvironment): GraphQLError {
        return GraphqlErrorBuilder.newError(env)
            .message(e.message ?: "Application error")
            .errorType(ErrorType.BAD_REQUEST)
            .extensions(mapOf(
                "status" to e.status.value()
            ))
            .build()
    }

}