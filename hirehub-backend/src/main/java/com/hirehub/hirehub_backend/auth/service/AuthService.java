package com.hirehub.hirehub_backend.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hirehub.hirehub_backend.auth.dto.LoginRequest;
import com.hirehub.hirehub_backend.auth.dto.LoginResponse;
import com.hirehub.hirehub_backend.auth.util.JwtUtil;
import com.hirehub.hirehub_backend.exception.ResourceNotFoundException;
import com.hirehub.hirehub_backend.user.entity.User;
import com.hirehub.hirehub_backend.user.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        // Find user by email
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Invalid email or password"));

        // Verify password
        if (!passwordEncoder.matches(
                request.password(), user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password");
        }

        // Check account status
        if (!user.isEnabled()) {
            throw new IllegalStateException(
                    "Your account is disabled");
        }

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail());

        // Return login response
        return new LoginResponse(
                token,
                "Bearer",
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }
}