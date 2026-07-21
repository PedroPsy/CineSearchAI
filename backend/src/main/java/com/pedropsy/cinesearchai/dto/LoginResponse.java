package com.pedropsy.cinesearchai.dto;

/**
 * Authentication response containing the JWT and the current user.
 */
public record LoginResponse(
        String accessToken,
        String type,
        long expiresIn,
        UserResponse user
) {
}