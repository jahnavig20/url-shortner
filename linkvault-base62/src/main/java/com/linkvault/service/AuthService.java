package com.linkvault.service;

import org.springframework.stereotype.Service;

import com.linkvault.dto.SignInRequest;
import com.linkvault.entity.User;
import com.linkvault.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User signIn(SignInRequest request) {
        if (request == null || request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new IllegalArgumentException("Username and password are required");
        }

        return userRepository.findByUsername(request.username())
                .orElseGet(() -> userRepository.save(new User(request.username(), request.password())));
    }

    public User login(SignInRequest request) {
        if (request == null || request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new IllegalArgumentException("Username and password are required");
        }

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.getPassword().equals(request.password())) {
            throw new IllegalArgumentException("Invalid password");
        }

        return user;
    }
}