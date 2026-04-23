package com.tnea.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminSetupRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 12, message = "Admin password must be at least 12 characters")
        String password
) {}