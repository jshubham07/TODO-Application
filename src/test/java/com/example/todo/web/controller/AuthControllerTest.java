package com.example.todo.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.application.dto.request.LoginUserRequest;
import com.example.todo.application.dto.request.RegisterUserRequest;
import com.example.todo.application.dto.response.AuthResponse;
import com.example.todo.application.dto.response.UserResponse;
import com.example.todo.application.port.input.LoginUserUseCase;
import com.example.todo.application.port.input.RegisterUserUseCase;
import com.example.todo.infrastructure.security.JwtAuthenticationFilter;
import com.example.todo.web.mapper.AuthWebMapper;
import com.example.todo.web.request.LoginWebRequest;
import com.example.todo.web.request.SignupWebRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(
        controllers = AuthController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class),
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class,
                UserDetailsServiceAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RegisterUserUseCase registerUserUseCase;

    @MockBean
    private LoginUserUseCase loginUserUseCase;

    @MockBean
    private AuthWebMapper authWebMapper;

    @Test
    void signupReturnsCreatedResponse() throws Exception {
        when(authWebMapper.toApplication(any(SignupWebRequest.class))).thenReturn(RegisterUserRequest.builder()
                .fullName("Shubham Jadhav")
                .email("shubham@example.com")
                .password("Password@123")
                .confirmPassword("Password@123")
                .build());
        when(registerUserUseCase.register(any())).thenReturn(authResponse());

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SignupPayload(
                                "Shubham Jadhav", "shubham@example.com", "Password@123", "Password@123"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").value("jwt-token"));
    }

    @Test
    void loginReturnsToken() throws Exception {
        when(authWebMapper.toApplication(any(LoginWebRequest.class))).thenReturn(LoginUserRequest.builder()
                .email("shubham@example.com")
                .password("Password@123")
                .build());
        when(loginUserUseCase.login(any())).thenReturn(authResponse());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginPayload("shubham@example.com", "Password@123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"));
    }

    private AuthResponse authResponse() {
        return AuthResponse.builder()
                .token("jwt-token")
                .tokenType("Bearer")
                .user(UserResponse.builder()
                        .userId("user-1")
                        .fullName("Shubham Jadhav")
                        .email("shubham@example.com")
                        .build())
                .build();
    }

    private record SignupPayload(String fullName, String email, String password, String confirmPassword) {
    }

    private record LoginPayload(String email, String password) {
    }
}
