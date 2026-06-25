package com.example.todo.application.port.input;

import com.example.todo.application.dto.request.LoginUserRequest;
import com.example.todo.application.dto.response.AuthResponse;

public interface LoginUserUseCase {
    AuthResponse login(LoginUserRequest request);
}
