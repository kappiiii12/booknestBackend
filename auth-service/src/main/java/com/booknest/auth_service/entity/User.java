package com.booknest.auth_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "Password is required")
    private String passwordHash;

    // ADMIN or USER
    @Builder.Default
    private String role = "USER";

    // LOCAL or GITHUB
    @Builder.Default
    private String provider = "LOCAL";

    private Long mobile;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
