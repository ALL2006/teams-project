package com.userman.service;

import com.userman.dto.*;
import com.userman.entity.User;
import com.userman.entity.UserStatus;
import com.userman.exception.InvalidCredentialsException;
import com.userman.exception.UserAccountException;
import com.userman.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        // Authenticate user
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));

        // Check if account is enabled
        if (!user.getEnabled()) {
            throw new UserAccountException("Account is disabled");
        }

        // Check account status
        if (user.getStatus() == UserStatus.LOCKED) {
            throw new UserAccountException("Account is locked");
        }

        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new UserAccountException("Account is inactive");
        }

        // Update last login
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // Generate tokens
        String token = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        log.info("User logged in successfully: {}", request.getUsername());

        return LoginResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .user(userService.mapToDTO(user))
                .expiresIn(3600L) // 1 hour
                .build();
    }

    @Transactional
    public void register(UserCreateRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new InvalidCredentialsException("Username already exists");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new InvalidCredentialsException("Email already exists");
        }

        userService.createUser(request);
        log.info("New user registered: {}", request.getUsername());
    }

    public LoginResponse refreshToken(String refreshToken) {
        String username = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid refresh token"));

        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new InvalidCredentialsException("Invalid refresh token");
        }

        String newToken = jwtService.generateToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);

        return LoginResponse.builder()
                .token(newToken)
                .refreshToken(newRefreshToken)
                .user(userService.mapToDTO(user))
                .expiresIn(3600L)
                .build();
    }
}
