package com.darum.employee_service.auth;

import com.darum.employee_service.common.ApplicationProperties;
import com.darum.employee_service.common.UserResponseMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;

@Service
@RequiredArgsConstructor
public class CreateUserServiceClient {

    private final RestTemplate restTemplate;
    private final ApplicationProperties applicationProperties;

    @Retryable(
            retryFor = {ResourceAccessException.class},
            noRetryFor = {UserAlreadyExistsException.class,
                    HttpClientErrorException.Conflict.class,
                    HttpClientErrorException.Forbidden.class,
                    AuthorizationDeniedException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public String createUser(CreateUserRequest request) {
        try {
            String encryptedPassword = Base64.getEncoder().encodeToString(request.getPassword().getBytes());
            request.setPassword(encryptedPassword);
            ResponseEntity<String> response = restTemplate.postForEntity(
                    applicationProperties.getAuthServiceBaseUrl() + "/api/users",
                    request,
                    String.class
            );
            return response.getBody();
        } catch (HttpClientErrorException.Conflict ex) {
            throw new UserAlreadyExistsException(UserResponseMessage.EMAIL_ALREADY_REGISTERED.get("message"), UserResponseMessage.EMAIL_ALREADY_REGISTERED.get("code"));
        } catch (ResourceAccessException ex) {
            throw ex;
        } catch (HttpClientErrorException.Unauthorized ex) {
            throw new TokenExpiryException(UserResponseMessage.JWT_EXPIRY_ERROR.get("message"), UserResponseMessage.JWT_EXPIRY_ERROR.get("code"));
        } catch (HttpClientErrorException.Forbidden | AuthorizationDeniedException ex) {
            throw new ForbiddenException(UserResponseMessage.FORBIDDEN_ERROR.get("message"), UserResponseMessage.FORBIDDEN_ERROR.get("code"));
        } catch (Exception ex) {
            throw new AuthServiceException(ex.getMessage(), UserResponseMessage.GENERIC_ERROR_RESPONSE.get("code"));
        }
    }

    @Recover
    public String recover(ResourceAccessException ex, CreateUserRequest request) {
        throw new AuthServiceException(UserResponseMessage.GENERIC_ERROR_RESPONSE.get("message"), UserResponseMessage.GENERIC_ERROR_RESPONSE.get("code"));
    }

    @Recover
    public String recover(UserAlreadyExistsException ex, CreateUserRequest request) {
        throw ex;
    }

    @Recover
    public String recover(AuthorizationDeniedException ex, CreateUserRequest request) {
        throw ex;
    }
}

