package com.deeplink.trauma_journaling.exception

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

data class ApiError(
        val msg: String,
        val success: Boolean = false
)

/**
 *  REST API용 exception 핸들링
 */
@ControllerAdvice
class GlobalExceptionHandler {
    
    // Validation (@Valid) 실패
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(e: MethodArgumentNotValidException): ResponseEntity<ApiError> {
        val msg = e.bindingResult.fieldErrors
                .firstOrNull()?.defaultMessage ?: "요청 본문이 유효하지 않습니다."
        return ResponseEntity.badRequest().body(ApiError(msg))
    }

    @ExceptionHandler(AppException::class)
    fun handleAppException(e: AppException): ResponseEntity<ApiError> =
            ResponseEntity.status(e.status).body(ApiError(e.message))
}