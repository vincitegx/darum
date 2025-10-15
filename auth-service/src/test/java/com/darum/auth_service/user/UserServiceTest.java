package com.darum.auth_service.user;

import com.darum.auth_service.common.UserResponseMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UserServiceTest {

    private UserService userService;
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        userMapper = mock(UserMapper.class);
        userService = new UserService(userRepository, userMapper, passwordEncoder);
    }

    @Test
    public void createUser_ValidRequest_ReturnsUserId() {
        CreateUserRequest request = new CreateUserRequest();
        request.setEmail("newuser@example.com");
        request.setPassword(Base64.getEncoder().encodeToString("rawPassword".getBytes()));
        request.setRole("ADMIN");

        Users savedUser = Users.builder()
                .publicId(UUID.randomUUID())
                .email(request.getEmail())
                .role("ADMIN")
                .build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode("rawPassword")).thenReturn("encodedPassword");
        when(userRepository.save(any(Users.class))).thenReturn(savedUser);

        String result = userService.createUser(request);

        assertNotNull(result);
        assertEquals(savedUser.getPublicId().toString(), result);
        verify(userRepository).save(any(Users.class));
    }

    @Test
    public void createUser_EmailAlreadyExists_ThrowsUserAlreadyExistsException() {
        CreateUserRequest request = new CreateUserRequest();
        request.setEmail("existing@example.com");
        request.setPassword(Base64.getEncoder().encodeToString("password".getBytes()));

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        UserAlreadyExistsException exception = assertThrows(UserAlreadyExistsException.class,
                () -> userService.createUser(request));

        assertEquals(UserResponseMessage.EMAIL_ALREADY_REGISTERED.get("code"), exception.getCode());
    }

    @Test
    public void createUser_NoRoleProvided_UsesDefaultRole() {
        CreateUserRequest request = new CreateUserRequest();
        request.setEmail("defaultrole@example.com");
        request.setPassword(Base64.getEncoder().encodeToString("password".getBytes()));
        Users savedUser = Users.builder()
                .publicId(UUID.randomUUID())
                .email(request.getEmail())
                .role(DefaultRoles.EMPLOYEE.name())
                .build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(Users.class))).thenReturn(savedUser);

        String result = userService.createUser(request);

        assertNotNull(result);
        verify(userRepository).save(argThat(user ->
                DefaultRoles.EMPLOYEE.name().equals(user.getRole())));
    }

    @Test
    public void deleteUser_ValidUserId_DeletesUser() {
        String userId = UUID.randomUUID().toString();
        userService.deleteUser(userId);
        verify(userRepository).deleteByPublicId(any(UUID.class));
    }

    @Test
    public void deleteUser_InvalidUserId_ThrowsIllegalStateException() {
        String invalidUserId = "invalid-uuid";
        assertThrows(UserException.class, () -> userService.deleteUser(invalidUserId));
    }
}