package com.example.todo.infrastructure.security;

import com.example.todo.application.port.output.UserRepositoryPort;
import com.example.todo.domain.exception.UserNotFoundException;
import com.example.todo.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepositoryPort userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        return toPrincipal(user);
    }

    public UserDetails loadUserById(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        return toPrincipal(user);
    }

    private AuthenticatedUser toPrincipal(User user) {
        return new AuthenticatedUser(user.getUserId(), user.getFullName(), user.getEmail(), user.getPassword());
    }
}
