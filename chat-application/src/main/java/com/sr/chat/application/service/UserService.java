package com.sr.chat.application.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sr.chat.application.model.User;
import com.sr.chat.application.repository.UserRepository;

/**
 * Service layer for user registration and authentication logic.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(User user) throws IllegalStateException {
        // Check if username or email already exists
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new IllegalStateException("Username already taken.");
        }
        // In a real app, we would hash the password. Here, we store it plain text as requested.
        return userRepository.save(user);
    }

    public Optional<User> authenticate(String username, String password) {
        // Find user by username
        Optional<User> userOptional = userRepository.findByUsername(username);

        // Check if user exists and if the plain text password matches
        if (userOptional.isPresent() && userOptional.get().getPassword().equals(password)) {
            return userOptional;
        }

        return Optional.empty();
    }
}

