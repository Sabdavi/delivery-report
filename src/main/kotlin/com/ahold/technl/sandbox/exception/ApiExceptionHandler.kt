package com.ahold.technl.sandbox.exception

import com.ahold.technl.sandbox.model.ErrorMessage
import com.fasterxml.jackson.databind.exc.InvalidFormatException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.time.Instant

@RestControllerAdvice
class ApiExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorMessage> {
        val fieldsValidationErrors = ex.bindingResult.fieldErrors
            .associate { it.field to it.defaultMessage }
            .entries
            .joinToString("; ") { "${it.key}: ${it.value}" }

        val message = "Request validation failed with $fieldsValidationErrors"
        return ResponseEntity.badRequest().body(ErrorMessage(message, Instant.now()))
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleParseError(ex: HttpMessageNotReadableException): ResponseEntity<ErrorMessage> {
        val message = when (val cause = ex.cause) {
            is InvalidFormatException -> when {
                cause.targetType == Instant::class.java ->
                    "startedAt must be a valid timestamp, e.g. 2023-10-09T12:45:34.678Z"
                cause.targetType.isEnum ->
                    "status must be one of IN_PROGRESS or DELIVERED"
                else ->
                    "Invalid value for field: ${cause.pathReference}"
            }
            else -> "Malformed JSON request"
        }
        return ResponseEntity.badRequest().body(ErrorMessage(message, Instant.now()))
    }

    @ExceptionHandler(NoBusinessSummaryExistException::class)
    fun handleNoBusinessSummaryExistException(ex: NoBusinessSummaryExistException): ResponseEntity<ErrorMessage> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ErrorMessage(ex.message ?: "No business summary available", Instant.now()))
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(ex: IllegalArgumentException): ResponseEntity<ErrorMessage> {
        return ResponseEntity.badRequest()
            .body(ErrorMessage(ex.message ?: "Invalid argument", Instant.now()))
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ResponseEntity<ErrorMessage> {
        log.error("Unhandled exception: {}", ex.message, ex)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorMessage("An unexpected error occurred. Please try again later.", Instant.now()))
    }
}
