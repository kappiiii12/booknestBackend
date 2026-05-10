package com.booknest.auth_service.service;

import com.booknest.auth_service.dto.*;
import com.booknest.auth_service.entity.User;
import com.booknest.auth_service.exception.ResourceNotFoundException;
import com.booknest.auth_service.exception.UserAlreadyExistsException;
import com.booknest.auth_service.repository.UserRepository;
import com.booknest.auth_service.security.JwtUtil;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // ── Register ───────────────────────────────────────────────────────────────

    @Override
    @CacheEvict(value = "users", allEntries = true)
    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException(
                    "Email already registered: " + request.getEmail());
        }

        String role = (request.getRole() != null
                && request.getRole().equalsIgnoreCase("ADMIN"))
                ? "ADMIN" : "USER";

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .mobile(request.getMobile())
                .build();

        User saved = userRepository.save(user);
        String token = jwtUtil.generateToken(saved.getEmail(), saved.getRole(), saved.getUserId());
        return new AuthResponse(token, saved.getRole(), saved.getUserId(), saved.getFullName(), null);
    }

    // ── Login ──────────────────────────────────────────────────────────────────

    @Override
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No account found for: " + request.getEmail()));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid password");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole(), user.getUserId());
        return new AuthResponse(token, user.getRole(), user.getUserId(), user.getFullName(), null);
    }

    // ── Token ──────────────────────────────────────────────────────────────────

    @Override
    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }

    @Override
    public String refreshToken(String token) {
        if (!jwtUtil.validateToken(token)) {
            throw new IllegalArgumentException("Token is invalid or expired");
        }
        String email  = jwtUtil.extractEmail(token);
        String role   = jwtUtil.extractRole(token);
        Long   userId = jwtUtil.extractUserId(token);
        return jwtUtil.generateToken(email, role, userId);
    }

    // ── Profile ────────────────────────────────────────────────────────────────

    @Override
    @Cacheable(value = "userByEmail", key = "#email")
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found: " + email));
    }

    @Override
    @Cacheable(value = "userById", key = "#userId")
    public User getUserById(Long userId) {
        return userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));
    }

    @Override
    @Caching(
            put  = { @CachePut(value = "userById", key = "#userId") },
            evict = {
                    @CacheEvict(value = "userByEmail", allEntries = true),
                    @CacheEvict(value = "users", allEntries = true)
            }
    )
    public User updateProfile(Long userId, UpdateProfileRequest request) {
        User user = getUserById(userId);
        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getMobile()   != null) user.setMobile(request.getMobile());
        return userRepository.save(user);
    }

    @Override
    @CacheEvict(value = "userById", key = "#userId")
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = getUserById(userId);

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "userById", key = "#userId"),
            @CacheEvict(value = "userByEmail", allEntries = true),
            @CacheEvict(value = "users", allEntries = true)
    })
    public void deleteAccount(Long userId) {
        User user = getUserById(userId);
        userRepository.delete(user);
    }

    // ── Admin ──────────────────────────────────────────────────────────────────

    @Override
    @Cacheable(value = "users", key = "'all'")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @Cacheable(value = "usersByRole", key = "#role")
    public List<User> getUsersByRole(String role) {
        return userRepository.findAllByRole(role.toUpperCase());
    }
}
