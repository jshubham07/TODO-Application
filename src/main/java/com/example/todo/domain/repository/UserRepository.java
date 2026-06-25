package com.example.todo.domain.repository;

import com.example.todo.domain.model.User;
import java.util.Optional;

public interface UserRepository {
    User save(User user);

    Optional<User> findById(String userId);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
