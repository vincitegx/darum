package com.darum.employee_service.auth;

import com.darum.employee_service.common.ApplicationProperties;
import com.darum.employee_service.common.UserResponseMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;


@Service
@RequiredArgsConstructor
public class DeleteUserServiceClient {
    private final RestTemplate restTemplate;
    private final ApplicationProperties applicationProperties;

    @Retryable(
            value = { ResourceAccessException.class },
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public void deleteUser(String userUUID) {
        try{
            restTemplate.delete(
                    applicationProperties.getAuthServiceBaseUrl() + "/api/users/"+ userUUID);
        }catch (ResourceAccessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AuthServiceException(ex.getMessage(), UserResponseMessage.GENERIC_ERROR_RESPONSE.get("code"));
        }
    }

    @Recover
    public String recoverFromRetry(ResourceAccessException ex, String userUUID) {
        throw new AuthServiceException(UserResponseMessage.GENERIC_ERROR_RESPONSE.get("message"), UserResponseMessage.GENERIC_ERROR_RESPONSE.get("code"));
    }
}

