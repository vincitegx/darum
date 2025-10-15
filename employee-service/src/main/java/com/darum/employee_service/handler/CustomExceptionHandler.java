package com.darum.employee_service.handler;

import com.darum.employee_service.auth.*;
import com.darum.employee_service.common.UserResponseMessage;
import com.darum.employee_service.department.DepartmentException;
import com.darum.employee_service.employee.EmployeeException;
import jakarta.persistence.NoResultException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.connector.ClientAbortException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutionException;

import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
@RequiredArgsConstructor
public class CustomExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(CustomExceptionHandler.class);
    private static final String METHOD_IS_NOT_ALLOWED = "This request method is not allowed on this endpoint. Please send a '%s' request";

    @ExceptionHandler(EmployeeException.class)
    public ResponseEntity<ErrorResponse> employeeException(EmployeeException exception) {
        return createErrorResponse(BAD_REQUEST, exception.getMessage(), exception.getCode());
    }

    @ExceptionHandler(DepartmentException.class)
    public ResponseEntity<ErrorResponse> departmentException(DepartmentException exception) {
        return createErrorResponse(BAD_REQUEST, exception.getMessage(), exception.getCode());
    }

    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ErrorResponse> serviceUnavailableException(ServiceUnavailableException exception) {
        return createErrorResponse(SERVICE_UNAVAILABLE, exception.getMessage(), exception.getCode());
    }

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<ErrorResponse> roleNotFoundException(RoleNotFoundException exception) {
        return createErrorResponse(NOT_FOUND, exception.getMessage(), exception.getCode());
    }

    @ExceptionHandler(AuthServiceException.class)
    public ResponseEntity<ErrorResponse> authServiceException(AuthServiceException exception) {
        return createErrorResponse(BAD_REQUEST, exception.getMessage(), exception.getCode());
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> userAlreadyExistsException(UserAlreadyExistsException exception) {
        return createErrorResponse(BAD_REQUEST, exception.getMessage(), exception.getCode());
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

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> noHandlerFoundException(NoHandlerFoundException e) {
        return createErrorResponse(BAD_REQUEST, "There is no mapping for this URL", e.getLocalizedMessage());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> methodNotSupportedException(HttpRequestMethodNotSupportedException exception) {
        HttpMethod supportedMethod = Objects.requireNonNull(exception.getSupportedHttpMethods()).iterator().next();
        return createErrorResponse(METHOD_NOT_ALLOWED, String.format(METHOD_IS_NOT_ALLOWED, supportedMethod), exception.getLocalizedMessage());
    }

    @ExceptionHandler(NoResultException.class)
    public ResponseEntity<ErrorResponse> notFoundException(NoResultException exception) {
        return createErrorResponse(NOT_FOUND, exception.getMessage(), exception.getLocalizedMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> illegalArgumentException(IllegalArgumentException exception) {
        return createErrorResponse(BAD_REQUEST, exception.getMessage(), exception.getLocalizedMessage());
    }

    @ExceptionHandler(TokenExpiryException.class)
    public ResponseEntity<ErrorResponse> tokenExpiryException(TokenExpiryException exception) {
        return createErrorResponse(UNAUTHORIZED, UserResponseMessage.JWT_EXPIRY_ERROR.get("message"), UserResponseMessage.JWT_EXPIRY_ERROR.get("code"));
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ErrorResponse> forbiddenException(ForbiddenException exception) {
        return createErrorResponse(FORBIDDEN, UserResponseMessage.FORBIDDEN_ERROR.get("message"), UserResponseMessage.FORBIDDEN_ERROR.get("code"));
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ErrorResponse> authorizationDeniedException(AuthorizationDeniedException exception) {
        return createErrorResponse(FORBIDDEN, UserResponseMessage.FORBIDDEN_ERROR.get("message"), UserResponseMessage.FORBIDDEN_ERROR.get("code"));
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

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> dataIntegrityViolationException(DataIntegrityViolationException ex) {
        String message = ex.getMostSpecificCause().getLocalizedMessage();
        return createErrorResponse(BAD_REQUEST, message, UserResponseMessage.GENERIC_ERROR_RESPONSE.get("code"));
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ErrorResponse> duplicateKeyException(DuplicateKeyException ex) {
        String message = ex.getMostSpecificCause().getLocalizedMessage();
        return createErrorResponse(BAD_REQUEST, message, UserResponseMessage.GENERIC_ERROR_RESPONSE.get("code"));
    }

    @ExceptionHandler(IOException.class)
    public void iOException(IOException exception) {
        logger.debug("Client aborted the connection");
    }

    @ExceptionHandler(ClientAbortException.class)
    public void handleClientAbortException(ClientAbortException ex) {
        logger.debug("Client aborted the connection", ex);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        logger.error("Request URL {} " , request.getRequestURL(), ex);
        return createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, UserResponseMessage.GENERIC_ERROR_RESPONSE.get("message"), UserResponseMessage.GENERIC_ERROR_RESPONSE.get("code"));
    }

    private ResponseEntity<ErrorResponse> createErrorResponse(HttpStatus httpStatus, String message, String code) {
        return ResponseEntity.status(httpStatus)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ErrorResponse(LocalDateTime.now(), httpStatus, message, code));
    }
}