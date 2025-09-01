package com.deeplink.trauma_journaling.common

import com.deeplink.trauma_journaling.exception.AppException
import jakarta.validation.ConstraintViolationException
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.reflect.MethodSignature
import org.springframework.stereotype.Component


@Target(AnnotationTarget.FUNCTION)
annotation class GraphQLPayload

@Aspect
@Component
class GraphQLPayloadAspect {
    @Around("@annotation(GraphQLPayload)")
    fun wrap(pjp: ProceedingJoinPoint): Any {
        return try {
            pjp.proceed()
        } catch (e: AppException) {
            toPayload(pjp, e.message ?: "처리 중 오류가 발생했습니다.")
        } catch (e: ConstraintViolationException) {
            val msg = e.constraintViolations.firstOrNull()?.message ?: "유효성 검사 실패"
            toPayload(pjp, msg)
        }
    }

    private fun toPayload(pjp: ProceedingJoinPoint, message: String): Any {
        val methodSignature = pjp.signature as MethodSignature
        val returnType = methodSignature.returnType.kotlin
        val ctor = returnType.constructors.first { it.parameters.size >= 2 } // (success, message)
        return ctor.call(false, message)
    }
}