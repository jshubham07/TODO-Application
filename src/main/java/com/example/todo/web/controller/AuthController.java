package com.example.todo.web.controller;

import com.example.todo.application.dto.response.AuthResponse;
import com.example.todo.application.port.input.LoginUserUseCase;
import com.example.todo.application.port.input.RegisterUserUseCase;
import com.example.todo.web.mapper.AuthWebMapper;
import com.example.todo.web.request.LoginWebRequest;
import com.example.todo.web.request.SignupWebRequest;
import com.example.todo.web.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Signup and login APIs")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUserUseCase loginUserUseCase;
    private final AuthWebMapper authWebMapper;

    @PostMapping("/signup")
    @Operation(summary = "Create a new user account")
    public ResponseEntity<ApiResponse<AuthResponse>> signup(@Valid @RequestBody SignupWebRequest request) {
        AuthResponse response = registerUserUseCase.register(authWebMapper.toApplication(request));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Signup successful", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and receive a JWT token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginWebRequest request) {
        AuthResponse response = loginUserUseCase.login(authWebMapper.toApplication(request));
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }
}
