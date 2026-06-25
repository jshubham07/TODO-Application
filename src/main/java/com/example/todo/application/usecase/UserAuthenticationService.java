package com.example.todo.application.usecase;

import com.example.todo.application.dto.request.LoginUserRequest;
import com.example.todo.application.dto.request.RegisterUserRequest;
import com.example.todo.application.dto.response.AuthResponse;
import com.example.todo.application.mapper.UserApplicationMapper;
import com.example.todo.application.port.input.LoginUserUseCase;
import com.example.todo.application.port.input.RegisterUserUseCase;
import com.example.todo.application.port.output.PasswordEncoderPort;
import com.example.todo.application.port.output.TokenServicePort;
import com.example.todo.application.port.output.UserRepositoryPort;
import com.example.todo.domain.exception.EmailAlreadyExistsException;
import com.example.todo.domain.exception.InvalidCredentialsException;
import com.example.todo.domain.exception.ValidationException;
import com.example.todo.domain.model.User;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserAuthenticationService implements RegisterUserUseCase, LoginUserUseCase {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$", Pattern.CASE_INSENSITIVE);

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenServicePort tokenService;
    private final UserApplicationMapper userMapper;

    @Override
    @Transactional
    public AuthResponse register(RegisterUserRequest request) {
        validateRegistration(request);
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        User user = User.builder()
                .userId(UUID.randomUUID().toString())
                .fullName(request.getFullName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);
        log.info("Registered user {}", savedUser.getUserId());
        return buildAuthResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginUserRequest request) {
        validateLogin(request);
        String email = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmail(email).orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        log.info("User {} logged in", user.getUserId());
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        return AuthResponse.builder()
                .token(tokenService.generateToken(user))
                .tokenType("Bearer")
                .user(userMapper.toResponse(user))
                .build();
    }

    private void validateRegistration(RegisterUserRequest request) {
        if (request == null) {
            throw new ValidationException("Registration request is required");
        }
        if (isBlank(request.getFullName())) {
            throw new ValidationException("Full name cannot be blank");
        }
        validateEmail(request.getEmail());
        validatePassword(request.getPassword());
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ValidationException("Password and confirm password must match");
        }
    }

    private void validateLogin(LoginUserRequest request) {
        if (request == null) {
            throw new ValidationException("Login request is required");
        }
        validateEmail(request.getEmail());
        if (isBlank(request.getPassword())) {
            throw new ValidationException("Password cannot be blank");
        }
    }

    private void validateEmail(String email) {
        if (isBlank(email)) {
            throw new ValidationException("Email cannot be blank");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Email must be valid");
        }
    }

    private void validatePassword(String password) {
        if (isBlank(password) || password.length() < 8) {
            throw new ValidationException("Password must contain at least eight characters");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
