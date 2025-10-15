package com.darum.auth_service.refresh;

import com.darum.auth_service.common.UserResponseMessage;
import com.darum.auth_service.login.JwtResponse;
import com.darum.auth_service.security.JWTUtil;
import com.darum.auth_service.user.UserDTO;
import com.darum.auth_service.user.UserMapper;
import com.darum.auth_service.user.Users;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RefreshTokenServiceTest {

    private RefreshTokenService refreshTokenService;
    private RefreshTokenRepository refreshTokenRepository;
    private JWTUtil jwtUtil;
    private UserMapper userMapper;

    private Users testUser;
    private UserDTO testUserDTO;

    @BeforeEach
    void setUp() {
        refreshTokenRepository = mock(RefreshTokenRepository.class);
        jwtUtil = mock(JWTUtil.class);
        userMapper = mock(UserMapper.class);

        refreshTokenService = new RefreshTokenService(refreshTokenRepository, jwtUtil, userMapper);

        testUser = Users.builder()
                .id(1L)
                .publicId(UUID.randomUUID())
                .email("test@example.com")
                .role("USER")
                .build();

        testUserDTO = new UserDTO();
        testUserDTO.setId(testUser.getPublicId().toString());
        testUserDTO.setEmail(testUser.getEmail());
    }

    @Test
    public void generateRefreshToken_ValidUser_ReturnsToken() {
        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        String token = refreshTokenService.generateRefreshToken(testUser);
        assertNotNull(token);
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    public void refreshToken_ValidToken_ReturnsJwtResponse() throws RefreshFailedException {
        String refreshTokenValue = "valid-refresh-token";
        String newJwtToken = "new-jwt-token";

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(refreshTokenValue);
        refreshToken.setExpiresAt(LocalDateTime.now().plusHours(1));
        refreshToken.setUser(testUser);

        when(refreshTokenRepository.findByToken(refreshTokenValue))
                .thenReturn(Optional.of(refreshToken));
        when(userMapper.apply(testUser)).thenReturn(testUserDTO);
        when(jwtUtil.generateJwtToken(refreshToken)).thenReturn(newJwtToken);
        JwtResponse response = refreshTokenService.refreshToken(testUserDTO, refreshTokenValue);
        assertNotNull(response);
        assertEquals(newJwtToken, response.getAuthToken());
        assertEquals(testUserDTO, response.getUser());
    }

    @Test
    public void validateRefreshToken_TokenNotFound_ThrowsRefreshFailedException() {
        String invalidToken = "invalid-token";
        when(refreshTokenRepository.findByToken(invalidToken)).thenReturn(Optional.empty());
        RefreshFailedException exception = assertThrows(RefreshFailedException.class,
                () -> refreshTokenService.validateRefreshToken(testUserDTO, invalidToken));
        assertEquals(UserResponseMessage.RT_EXPIRY_ERROR.get("code"), exception.getCode());
    }

    @Test
    public void validateRefreshToken_ExpiredToken_ThrowsRefreshFailedException() {
        String expiredToken = "expired-token";
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(expiredToken);
        refreshToken.setExpiresAt(LocalDateTime.now().minusHours(1));
        refreshToken.setUser(testUser);

        when(refreshTokenRepository.findByToken(expiredToken)).thenReturn(Optional.of(refreshToken));
        RefreshFailedException exception = assertThrows(RefreshFailedException.class,
                () -> refreshTokenService.validateRefreshToken(testUserDTO, expiredToken));

        assertEquals(UserResponseMessage.RT_EXPIRY_ERROR.get("code"), exception.getCode());
        verify(refreshTokenRepository).deleteByToken(expiredToken);
    }

    @Test
    public void validateRefreshToken_UserMismatch_ThrowsRefreshFailedException() {
        String validToken = "valid-token";
        UserDTO differentUser = new UserDTO();
        differentUser.setId(UUID.randomUUID().toString());
        differentUser.setEmail("different@example.com");

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(validToken);
        refreshToken.setExpiresAt(LocalDateTime.now().plusHours(1));
        refreshToken.setUser(testUser);

        when(refreshTokenRepository.findByToken(validToken)).thenReturn(Optional.of(refreshToken));
        when(userMapper.apply(testUser)).thenReturn(testUserDTO);
        RefreshFailedException exception = assertThrows(RefreshFailedException.class,
                () -> refreshTokenService.validateRefreshToken(differentUser, validToken));

        assertEquals(UserResponseMessage.RT_EXPIRY_ERROR.get("code"), exception.getCode());
    }

    @Test
    public void existByToken_TokenExists_ReturnsTrue() {
        // Arrange
        String existingToken = "existing-token";
        when(refreshTokenRepository.findByToken(existingToken))
                .thenReturn(Optional.of(new RefreshToken()));
        boolean exists = refreshTokenService.existByToken(existingToken);
        assertTrue(exists);
    }

    @Test
    public void deleteRefreshToken_ValidToken_DeletesToken() {
        String tokenToDelete = "token-to-delete";
        refreshTokenService.deleteRefreshToken(tokenToDelete);
        verify(refreshTokenRepository).deleteByToken(tokenToDelete);
    }
}