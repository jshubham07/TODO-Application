package com.example.todo.application.port.input;

import com.example.todo.application.dto.request.RegisterUserRequest;
import com.example.todo.application.dto.response.AuthResponse;

public interface RegisterUserUseCase {
    AuthResponse register(RegisterUserRequest request);
}
