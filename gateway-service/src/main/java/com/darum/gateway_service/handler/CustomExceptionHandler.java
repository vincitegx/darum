package com.darum.gateway_service.handler;

import com.darum.gateway_service.common.UserResponseMessage;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.ExecutionException;

import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
public class CustomExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(CustomExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> notFoundException(NotFoundException exception) {
        return createErrorResponse(SERVICE_UNAVAILABLE, exception.getMessage(), UserResponseMessage.GENERIC_ERROR_RESPONSE.get("message"));
    }

    @ExceptionHandler(ExecutionException.class)
    public ResponseEntity<ErrorResponse> executionException(ExecutionException exception) {
        return createErrorResponse(INTERNAL_SERVER_ERROR, exception.getMessage(), exception.getLocalizedMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> constraintException(ConstraintViolationException constraintViolationException) {
        Set<ConstraintViolation<?>> violations = constraintViolationException.getConstraintViolations();
        String errorMessage = UserResponseMessage.GENERIC_ERROR_RESPONSE.get("message");
        if (!violations.isEmpty()) {
            errorMessage = violations.stream().findFirst().get().getMessage();
        }
        return createErrorResponse(BAD_REQUEST, errorMessage, UserResponseMessage.GENERIC_ERROR_RESPONSE.get("code"));
    }

    @ExceptionHandler(UnsupportedOperationException.class)
    public ResponseEntity<ErrorResponse> unsupportedOperationException(UnsupportedOperationException exception) {
        return createErrorResponse(BAD_REQUEST, exception.getMessage(), exception.getLocalizedMessage());
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<ErrorResponse> restClientException(RestClientException exception) {
        return createErrorResponse(BAD_REQUEST, exception.getMessage(), exception.getLocalizedMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> illegalArgumentException(IllegalArgumentException exception) {
        return createErrorResponse(BAD_REQUEST, exception.getMessage(), exception.getLocalizedMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> illegalStateException(IllegalStateException exception) {
        return createErrorResponse(BAD_REQUEST, exception.getMessage(), exception.getLocalizedMessage());
    }

    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<ErrorResponse> httpClientErrorException(HttpClientErrorException exception) {
        return createErrorResponse(TOO_MANY_REQUESTS, exception.getMessage(), UserResponseMessage.TOO_MANY_REQUEST_ERROR.get("code"));
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorResponse> nullPointerException(NullPointerException exception) {
        return createErrorResponse(BAD_REQUEST, exception.getMessage(), UserResponseMessage.GENERIC_ERROR_RESPONSE.get("code"));
    }

    @ExceptionHandler(IOException.class)
    public void iOException(IOException exception) {
        logger.debug("Client aborted the connection");
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        return createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, UserResponseMessage.GENERIC_ERROR_RESPONSE.get("message"), UserResponseMessage.GENERIC_ERROR_RESPONSE.get("code"));
    }

    private ResponseEntity<ErrorResponse> createErrorResponse(HttpStatus httpStatus, String message, String code) {
        return ResponseEntity.status(httpStatus)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ErrorResponse(LocalDateTime.now(), httpStatus, message, code));
    }
}