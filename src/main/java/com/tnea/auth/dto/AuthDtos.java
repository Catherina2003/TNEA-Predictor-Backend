package com.tnea.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    /** Returned on successful login — no token in body; JWT is in the httpOnly cookie */
    public record AuthResponse(
            Integer id,
            String name,
            String email,
            boolean emailVerified
    ) {}

    public record ForgotPasswordRequest(
            @NotBlank @Email String email
    ) {}

    public record ResetPasswordRequest(
            @NotBlank String token,
            @NotBlank @Size(min = 8, message = "Password must be at least 8 characters")
            String newPassword
    ) {}

    /** Generic message response for operations that return only a status message */
    public record MessageResponse(String message) {}
}