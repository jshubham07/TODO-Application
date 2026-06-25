package com.example.todo.application.port.output;

import com.example.todo.domain.model.User;

public interface TokenServicePort {
    String generateToken(User user);
}
