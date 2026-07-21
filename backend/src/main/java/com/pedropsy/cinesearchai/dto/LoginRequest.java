package com.pedropsy.cinesearchai.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Login payload used to issue JWTs.
 */
public record LoginRequest(
        @Email @NotBlank String email,
        @NotBlank String password
) {
}