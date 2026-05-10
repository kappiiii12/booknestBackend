package com.booknest.auth_service.service;

import com.booknest.auth_service.dto.*;
import com.booknest.auth_service.entity.User;

import java.util.List;

public interface AuthService {

    // Authentication
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);

    // Token
    boolean validateToken(String token);
    String  refreshToken(String token);

    // Profile
    User   getUserByEmail(String email);
    User   getUserById(Long userId);
    User   updateProfile(Long userId, UpdateProfileRequest request);
    void   changePassword(Long userId, ChangePasswordRequest request);
    void   deleteAccount(Long userId);

    // Admin
    List<User> getAllUsers();
    List<User> getUsersByRole(String role);
}
