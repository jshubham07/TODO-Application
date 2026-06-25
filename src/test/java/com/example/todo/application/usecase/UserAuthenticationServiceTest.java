package com.example.todo.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.todo.application.dto.request.LoginUserRequest;
import com.example.todo.application.dto.request.RegisterUserRequest;
import com.example.todo.application.dto.response.AuthResponse;
import com.example.todo.application.mapper.UserApplicationMapper;
import com.example.todo.application.port.output.PasswordEncoderPort;
import com.example.todo.application.port.output.TokenServicePort;
import com.example.todo.application.port.output.UserRepositoryPort;
import com.example.todo.domain.exception.EmailAlreadyExistsException;
import com.example.todo.domain.exception.InvalidCredentialsException;
import com.example.todo.domain.model.User;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class UserAuthenticationServiceTest {

    private InMemoryUserRepository repository;
    private UserAuthenticationService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUserRepository();
        service = new UserAuthenticationService(repository, new FakePasswordEncoder(), new FakeTokenService(),
                Mappers.getMapper(UserApplicationMapper.class));
    }

    @Test
    void registersUserWithEncodedPasswordAndToken() {
        AuthResponse response = service.register(RegisterUserRequest.builder()
                .fullName("Shubham Jadhav")
                .email("SHUBHAM@example.com")
                .password("Password@123")
                .confirmPassword("Password@123")
                .build());

        assertThat(response.getToken()).startsWith("token-");
        assertThat(response.getUser().getEmail()).isEqualTo("shubham@example.com");
        assertThat(repository.usersByEmail.get("shubham@example.com").getPassword()).startsWith("encoded:");
    }

    @Test
    void preventsDuplicateEmail() {
        RegisterUserRequest request = RegisterUserRequest.builder()
                .fullName("Shubham Jadhav")
                .email("shubham@example.com")
                .password("Password@123")
                .confirmPassword("Password@123")
                .build();
        service.register(request);

        assertThatThrownBy(() -> service.register(request)).isInstanceOf(EmailAlreadyExistsException.class);
    }

    @Test
    void rejectsInvalidLoginPassword() {
        service.register(RegisterUserRequest.builder()
                .fullName("Shubham Jadhav")
                .email("shubham@example.com")
                .password("Password@123")
                .confirmPassword("Password@123")
                .build());

        assertThatThrownBy(() -> service.login(LoginUserRequest.builder()
                .email("shubham@example.com")
                .password("wrong-password")
                .build()))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    private static class InMemoryUserRepository implements UserRepositoryPort {
        private final Map<String, User> usersById = new HashMap<>();
        private final Map<String, User> usersByEmail = new HashMap<>();

        @Override
        public User save(User user) {
            usersById.put(user.getUserId(), user);
            usersByEmail.put(user.getEmail(), user);
            return user;
        }

        @Override
        public Optional<User> findById(String userId) {
            return Optional.ofNullable(usersById.get(userId));
        }

        @Override
        public Optional<User> findByEmail(String email) {
            return Optional.ofNullable(usersByEmail.get(email.toLowerCase(Locale.ROOT)));
        }

        @Override
        public boolean existsByEmail(String email) {
            return usersByEmail.containsKey(email.toLowerCase(Locale.ROOT));
        }
    }

    private static class FakePasswordEncoder implements PasswordEncoderPort {
        @Override
        public String encode(String rawPassword) {
            return "encoded:" + rawPassword;
        }

        @Override
        public boolean matches(String rawPassword, String encodedPassword) {
            return encodedPassword.equals("encoded:" + rawPassword);
        }
    }

    private static class FakeTokenService implements TokenServicePort {
        @Override
        public String generateToken(User user) {
            return "token-" + user.getUserId();
        }
    }
}
