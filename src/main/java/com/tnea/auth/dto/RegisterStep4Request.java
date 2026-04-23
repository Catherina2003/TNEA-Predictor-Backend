package com.tnea.auth.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** Step 4 — Marks entry */
public record RegisterStep4Request(

        @NotNull(message = "Maths marks are required")
        @Min(value = 0, message = "Marks cannot be negative")
        @Max(value = 100, message = "Marks cannot exceed 100")
        BigDecimal maths,

        @NotNull(message = "Subject 1 marks are required")
        @Min(value = 0, message = "Marks cannot be negative")
        @Max(value = 100, message = "Marks cannot exceed 100")
        BigDecimal subject1,

        @NotNull(message = "Subject 2 marks are required")
        @Min(value = 0, message = "Marks cannot be negative")
        @Max(value = 100, message = "Marks cannot exceed 100")
        BigDecimal subject2
) {}