package com.darum.auth_service.refresh;

import com.darum.auth_service.common.UserResponseMessage;
import com.darum.auth_service.login.JwtResponse;
import com.darum.auth_service.security.JWTUtil;
import com.darum.auth_service.user.UserDTO;
import com.darum.auth_service.user.UserMapper;
import com.darum.auth_service.user.Users;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@AllArgsConstructor
@Transactional
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JWTUtil jwtUtil;
    private final UserMapper userMapper;
    private final Clock clock = Clock.systemDefaultZone();

    public String generateRefreshToken(Users user) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(1));
        refreshToken.setUser(user);
        refreshTokenRepository.save(refreshToken);
        return refreshToken.getToken();
    }

    public JwtResponse refreshToken(UserDTO user, String token) throws RefreshFailedException {
        RefreshToken refreshToken = validateRefreshToken(user, token);
        String authToken = jwtUtil.generateJwtToken(refreshToken);
        return new JwtResponse(authToken, user);
    }

    public RefreshToken validateRefreshToken(UserDTO userDto, String token) throws RefreshFailedException {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RefreshFailedException(UserResponseMessage.RT_EXPIRY_ERROR.get("message"), UserResponseMessage.RT_EXPIRY_ERROR.get("code")));
        if (refreshToken.getExpiresAt().isBefore(LocalDateTime.now(clock))) {
            deleteRefreshToken(refreshToken.getToken());
            throw new RefreshFailedException(UserResponseMessage.RT_EXPIRY_ERROR.get("message"), UserResponseMessage.RT_EXPIRY_ERROR.get("code"));
        }
        UserDTO user = userMapper.apply(refreshToken.getUser());
        if (!user.getId().equals(userDto.getId())) {
            throw new RefreshFailedException(UserResponseMessage.RT_EXPIRY_ERROR.get("message"), UserResponseMessage.RT_EXPIRY_ERROR.get("code"));
        }
        return refreshToken;
    }

    public boolean existByToken(String token) {
        return refreshTokenRepository.findByToken(token).isPresent();
    }

    public void deleteRefreshToken(String token) {
        refreshTokenRepository.deleteByToken(token);
    }
}
