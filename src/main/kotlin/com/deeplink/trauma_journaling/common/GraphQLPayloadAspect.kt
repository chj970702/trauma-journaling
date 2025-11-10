package com.deeplink.trauma_journaling.common

import com.deeplink.trauma_journaling.exception.AppException
import jakarta.validation.ConstraintViolationException
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.reflect.MethodSignature
import org.springframework.stereotype.Component
import kotlin.reflect.KParameter
import kotlin.reflect.full.primaryConstructor


@Target(AnnotationTarget.FUNCTION)
annotation class GraphQLPayload

/**
 *  에러 발생 시 GraphQL 표준 에러 응답 포맷이 아닌 커스텀 포맷으로
 */
@Aspect
@Component
class GraphQLPayloadAspect {

    private val log = logger()

    @Around("@annotation(GraphQLPayload)")
    fun wrap(pjp: ProceedingJoinPoint): Any {
        return try {
            pjp.proceed()
        } catch (e: AppException) {
            // toPayload(pjp, e.message ?: "처리 중 오류가 발생했습니다.")
        } catch (e: ConstraintViolationException) {
            /**
             *  Request Validation
             *  인자 바인딩 시점에는 AOP를 못타기 때문에 Validation이 컨트롤러 까지는 확인안하고,
             *  이후 서비스 레이어에서 확인해야 AOP에서 catch 후, 커스텀 에러 포맷 응답
             */
            val msg = e.constraintViolations.firstOrNull()?.message ?: "유효성 검사 실패"
            toPayload(pjp, msg)
        } catch (t: Throwable) {    // 최상위 예외 타입 (위에서 안잡힌 모든 에러 다 잡아서 동일포맷으로)
            log.error(t.message)
            toPayload(pjp, "일시적인 오류가 발생했습니다.")
        }
    }

    private fun toPayload(pjp: ProceedingJoinPoint, message: String): Any {
        val kClass = (pjp.signature as MethodSignature).returnType.kotlin
        val ctor = kClass.primaryConstructor ?: kClass.constructors.first()

        val args = mutableMapOf<KParameter, Any?>()
        ctor.parameters.forEach { p ->
            when (p.name) {
                "result" -> args[p] = false
                "message" -> args[p] = message
                "data" -> args[p] = null
                // 나머지는 기본값이 있으면 omit
                else -> { /* omit */ }
            }
        }
        return ctor.callBy(args)
    }
}