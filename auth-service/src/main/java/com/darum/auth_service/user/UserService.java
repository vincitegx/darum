package com.darum.auth_service.user;

import com.darum.auth_service.common.UserResponseMessage;
import com.darum.auth_service.util.BaseUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public String createUser(CreateUserRequest request) {
        byte[] decodedBytes = Base64.getDecoder().decode(request.getPassword());
        String rawPassword = new String(decodedBytes);
        if (userRepository.existsByEmail(request.getEmail())) {
            throw  new UserAlreadyExistsException(UserResponseMessage.EMAIL_ALREADY_REGISTERED.get("message"), UserResponseMessage.EMAIL_ALREADY_REGISTERED.get("code"));
        }
        Users user = new Users();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(rawPassword));
        String role = request.getRole() == null ? DefaultRoles.EMPLOYEE.name() : request.getRole();
        user.setRole(role);
        user = userRepository.save(user);
        return user.getPublicId().toString();
    }

    @Transactional
    public void deleteUser(String userId) {
        UUID userUUID = BaseUtil.convertStringToUUID(userId);
        userRepository.deleteByPublicId(userUUID);
    }

    public UserDTO getUserByEmail(String mail) {
        Users user= userRepository.findByEmail(mail).orElseThrow(()-> new UserException(UserResponseMessage.USER_NOT_FOUND.get("message"), UserResponseMessage.USER_NOT_FOUND.get("code")));
        return userMapper.apply(user);
    }
}
