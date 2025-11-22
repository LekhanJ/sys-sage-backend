package com.syssage.SysSageBackend.service;

import com.syssage.SysSageBackend.config.JwtUtil;
import com.syssage.SysSageBackend.dto.LoginRequest;
import com.syssage.SysSageBackend.dto.RegisterRequest;
import com.syssage.SysSageBackend.dto.UserResponse;
import com.syssage.SysSageBackend.entity.User;
import com.syssage.SysSageBackend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> register(RegisterRequest request) {
        // Validate request
        if (request.getUsername() == null || request.getPassword() == null || request.getEmail() == null) {
            throw new IllegalArgumentException("Username, password, and email are required");
        }

        // Check if user already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setIsActive(true);

        User savedUser = userRepository.save(user);

        // Generate tokens
        String accessToken = jwtUtil.generateAccessToken(savedUser.getId(), savedUser.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(savedUser.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User registered successfully");
        response.put("user", new UserResponse(savedUser));
        response.put("accessToken", accessToken);
        response.put("refreshToken", refreshToken);

        return response;
    }

    public Map<String, Object> login(LoginRequest request) {
        // Find user by username or email
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        if (!userOpt.isPresent()) {
            userOpt = userRepository.findByEmail(request.getUsername());
        }

        if (!userOpt.isPresent()) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        User user = userOpt.get();

        // Check password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        // Check if user is active
        if (!user.getIsActive()) {
            throw new IllegalArgumentException("Account is deactivated");
        }

        // Generate tokens
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Login successful");
        response.put("user", new UserResponse(user));
        response.put("accessToken", accessToken);
        response.put("refreshToken", refreshToken);

        return response;
    }

    public Map<String, Object> refreshToken(String refreshToken) {
        // Validate refresh token
        if (!jwtUtil.isValidTokenType(refreshToken, "refresh")) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        Optional<User> userOpt = userRepository.findById(userId);

        if (!userOpt.isPresent()) {
            throw new IllegalArgumentException("User not found");
        }

        User user = userOpt.get();
        if (!user.getIsActive()) {
            throw new IllegalArgumentException("Account is deactivated");
        }

        // Generate new access token
        String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Token refreshed successfully");
        response.put("accessToken", newAccessToken);

        return response;
    }
}
