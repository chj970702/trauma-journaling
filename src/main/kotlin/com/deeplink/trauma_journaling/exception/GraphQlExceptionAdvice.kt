package com.deeplink.trauma_journaling.exception

import graphql.GraphQLError
import graphql.GraphqlErrorBuilder
import graphql.schema.DataFetchingEnvironment
import jakarta.validation.ConstraintViolationException
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler
import org.springframework.graphql.execution.ErrorType
import org.springframework.web.bind.annotation.ControllerAdvice

// AOP로 AppException / ConstraintViolationException을 잡고있어서 못잡는 부분만 catch
@ControllerAdvice
class GraphQlExceptionAdvice {

    @GraphQlExceptionHandler(AppException::class)
    fun handleAppException(e: AppException, env: DataFetchingEnvironment): GraphQLError {
        return GraphqlErrorBuilder.newError(env)
            .message(e.message ?: "Application error")
            .build()
    }

    @GraphQlExceptionHandler(ConstraintViolationException::class)
    fun handleValidation(e: ConstraintViolationException, env: DataFetchingEnvironment): GraphQLError {
        val msg = e.constraintViolations.joinToString("; ") { v -> v.message }
        return GraphqlErrorBuilder.newError(env)
                .message(msg)
                .build()
    }

}