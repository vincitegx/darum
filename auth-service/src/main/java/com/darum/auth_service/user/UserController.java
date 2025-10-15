package com.darum.auth_service.user;

import com.darum.auth_service.common.UserResponseMessage;
import com.darum.auth_service.util.EncryptionUtils;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime;
import java.util.Optional;

@RestController
@RequestMapping("api/users")
@RequiredArgsConstructor
@Validated
@Slf4j
@Hidden
public class UserController {

    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<String> createUser(@Valid @RequestBody CreateUserRequest request, BindingResult bindingResult) {
        log.info("Creating user {} at {} ", EncryptionUtils.maskEmail(request.getEmail()), ZonedDateTime.now());
        if (bindingResult.hasErrors()) {
            log.error("Invalid create user request: {}", bindingResult.getAllErrors().get(0).getDefaultMessage());
            Optional<ObjectError> objectError = bindingResult.getAllErrors().stream().findFirst();
            if (objectError.isPresent()) {
                throw new UserException(objectError.get().getDefaultMessage(), UserResponseMessage.INVALID_REQUEST.get("code"));
            }
            throw new UserException(UserResponseMessage.INVALID_REQUEST.get("message"), UserResponseMessage.INVALID_REQUEST.get("code"));
        }
        try{
            String response = userService.createUser(request);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch (UserAlreadyExistsException exception){
            return new ResponseEntity<>(exception.getMessage(), HttpStatus.CONFLICT);
        }
    }

    @DeleteMapping("{userId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteUser(@NotBlank(message = "Department ID is required") @PathVariable(name = "userId") String userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}
