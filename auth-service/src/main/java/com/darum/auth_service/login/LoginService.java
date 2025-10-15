package com.darum.auth_service.login;

import com.darum.auth_service.common.UserResponseMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoginService {
    private final AuthenticationManager authenticationManager;

    public Authentication login(LoginRequest request) throws LoginException {
        try {
            return authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        }catch (DisabledException ex) {
            throw new LoginException(ex.getMessage(), UserResponseMessage.ACCOUNT_DISABLED.get("code"));
        } catch (LockedException ex) {
            throw new LoginException(ex.getMessage(), UserResponseMessage.ACCOUNT_LOCKED.get("code"));
        }catch (BadCredentialsException ex){
            throw new LoginException(UserResponseMessage.INCORRECT_CREDENTIALS.get("message"), UserResponseMessage.INCORRECT_CREDENTIALS.get("code"));
        }
    }
}
