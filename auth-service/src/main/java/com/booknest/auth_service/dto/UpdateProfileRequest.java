package com.booknest.auth_service.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String fullName;
    private Long mobile;
}
