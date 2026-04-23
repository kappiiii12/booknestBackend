package com.booknest.auth_service.service;

import com.booknest.auth_service.dto.*;
import com.booknest.auth_service.entity.User;
import com.booknest.auth_service.exception.ResourceNotFoundException;
import com.booknest.auth_service.exception.UserAlreadyExistsException;
import com.booknest.auth_service.repository.UserRepository;
import com.booknest.auth_service.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthServiceImpl Unit Tests")
class AuthServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .userId(1L)
                .fullName("John Doe")
                .email("john@example.com")
                .passwordHash("hashedPassword")
                .role("USER")
                .mobile(9876543210L)
                .build();
    }

    // ── Register ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("register: success - new email creates user and returns token")
    void register_success() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("John Doe");
        request.setEmail("john@example.com");
        request.setPassword("password123");
        request.setMobile(9876543210L);

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(jwtUtil.generateToken("john@example.com", "USER", 1L)).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getRole()).isEqualTo("USER");
        assertThat(response.getUserId()).isEqualTo(1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("register: admin role - sets role to ADMIN when request role is ADMIN")
    void register_adminRole() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Admin User");
        request.setEmail("admin@example.com");
        request.setPassword("adminpass");
        request.setRole("ADMIN");

        User adminUser = User.builder()
                .userId(2L).fullName("Admin User")
                .email("admin@example.com")
                .passwordHash("hashedAdmin")
                .role("ADMIN").build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode("adminpass")).thenReturn("hashedAdmin");
        when(userRepository.save(any(User.class))).thenReturn(adminUser);
        when(jwtUtil.generateToken("admin@example.com", "ADMIN", 2L)).thenReturn("admin-token");

        AuthResponse response = authService.register(request);

        assertThat(response.getRole()).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("register: throws UserAlreadyExistsException when email already exists")
    void register_emailAlreadyExists_throws() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("john@example.com");
        request.setFullName("John Doe");
        request.setPassword("password123");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("john@example.com");

        verify(userRepository, never()).save(any());
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("login: success - valid credentials return AuthResponse with token")
    void login_success() {
        LoginRequest request = new LoginRequest();
        request.setEmail("john@example.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("john@example.com", "USER", 1L)).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getFullName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("login: throws ResourceNotFoundException when email not found")
    void login_userNotFound_throws() {
        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@example.com");
        request.setPassword("password");

        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("unknown@example.com");
    }

    @Test
    @DisplayName("login: throws IllegalArgumentException when password is wrong")
    void login_wrongPassword_throws() {
        LoginRequest request = new LoginRequest();
        request.setEmail("john@example.com");
        request.setPassword("wrongpassword");

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrongpassword", "hashedPassword")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid password");
    }

    // ── Token ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("validateToken: delegates call to JwtUtil")
    void validateToken_delegates() {
        when(jwtUtil.validateToken("some-token")).thenReturn(true);

        boolean result = authService.validateToken("some-token");

        assertThat(result).isTrue();
        verify(jwtUtil).validateToken("some-token");
    }

    @Test
    @DisplayName("refreshToken: returns new token for valid token")
    void refreshToken_valid() {
        when(jwtUtil.validateToken("old-token")).thenReturn(true);
        when(jwtUtil.extractEmail("old-token")).thenReturn("john@example.com");
        when(jwtUtil.extractRole("old-token")).thenReturn("USER");
        when(jwtUtil.extractUserId("old-token")).thenReturn(1L);
        when(jwtUtil.generateToken("john@example.com", "USER", 1L)).thenReturn("new-token");

        String newToken = authService.refreshToken("old-token");

        assertThat(newToken).isEqualTo("new-token");
    }

    @Test
    @DisplayName("refreshToken: throws IllegalArgumentException when token is invalid")
    void refreshToken_invalid_throws() {
        when(jwtUtil.validateToken("bad-token")).thenReturn(false);

        assertThatThrownBy(() -> authService.refreshToken("bad-token"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("invalid or expired");
    }

    // ── Profile ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getUserByEmail: returns user when found")
    void getUserByEmail_found() {
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(sampleUser));

        User user = authService.getUserByEmail("john@example.com");

        assertThat(user).isNotNull();
        assertThat(user.getEmail()).isEqualTo("john@example.com");
    }

    @Test
    @DisplayName("getUserByEmail: throws ResourceNotFoundException when not found")
    void getUserByEmail_notFound_throws() {
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.getUserByEmail("ghost@example.com"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("ghost@example.com");
    }

    @Test
    @DisplayName("getUserById: returns user when found")
    void getUserById_found() {
        when(userRepository.findByUserId(1L)).thenReturn(Optional.of(sampleUser));

        User user = authService.getUserById(1L);

        assertThat(user.getUserId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getUserById: throws ResourceNotFoundException when not found")
    void getUserById_notFound_throws() {
        when(userRepository.findByUserId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.getUserById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("updateProfile: updates fullName and mobile when provided")
    void updateProfile_updatesFields() {
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFullName("Jane Doe");
        request.setMobile(1234567890L);

        when(userRepository.findByUserId(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User updated = authService.updateProfile(1L, request);

        assertThat(updated.getFullName()).isEqualTo("Jane Doe");
        assertThat(updated.getMobile()).isEqualTo(1234567890L);
        verify(userRepository).save(sampleUser);
    }

    @Test
    @DisplayName("changePassword: updates password hash when old password matches")
    void changePassword_success() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword("password123");
        request.setNewPassword("newSecret");

        when(userRepository.findByUserId(1L)).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(true);
        when(passwordEncoder.encode("newSecret")).thenReturn("newHashedPassword");

        authService.changePassword(1L, request);

        verify(userRepository).save(sampleUser);
        assertThat(sampleUser.getPasswordHash()).isEqualTo("newHashedPassword");
    }

    @Test
    @DisplayName("changePassword: throws IllegalArgumentException when old password is wrong")
    void changePassword_wrongOldPassword_throws() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword("wrongOld");
        request.setNewPassword("newSecret");

        when(userRepository.findByUserId(1L)).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrongOld", "hashedPassword")).thenReturn(false);

        assertThatThrownBy(() -> authService.changePassword(1L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Old password is incorrect");
    }

    @Test
    @DisplayName("deleteAccount: calls delete on repository")
    void deleteAccount_success() {
        when(userRepository.findByUserId(1L)).thenReturn(Optional.of(sampleUser));

        authService.deleteAccount(1L);

        verify(userRepository).delete(sampleUser);
    }

    // ── Admin ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllUsers: returns list of all users")
    void getAllUsers_returnsList() {
        when(userRepository.findAll()).thenReturn(List.of(sampleUser));

        List<User> users = authService.getAllUsers();

        assertThat(users).hasSize(1);
        assertThat(users.get(0).getEmail()).isEqualTo("john@example.com");
    }

    @Test
    @DisplayName("getUsersByRole: returns users with given role in uppercase")
    void getUsersByRole_returnsList() {
        when(userRepository.findAllByRole("USER")).thenReturn(List.of(sampleUser));

        List<User> users = authService.getUsersByRole("user");

        assertThat(users).hasSize(1);
        verify(userRepository).findAllByRole("USER");
    }
}
