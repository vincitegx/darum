package com.darum.auth_service.security;

import com.darum.auth_service.common.CustomUserDetails;
import com.darum.auth_service.common.UserResponseMessage;
import com.darum.auth_service.user.UserRepository;
import com.darum.auth_service.user.Users;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Users user = userRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException(UserResponseMessage.GENERIC_ERROR_RESPONSE.get("message")));
        return new CustomUserDetails(user);
    }
}
