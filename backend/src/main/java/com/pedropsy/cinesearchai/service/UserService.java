package com.pedropsy.cinesearchai.service;

import com.pedropsy.cinesearchai.dto.LoginRequest;
import com.pedropsy.cinesearchai.dto.LoginResponse;
import com.pedropsy.cinesearchai.dto.RegisterRequest;
import com.pedropsy.cinesearchai.dto.UserResponse;
import com.pedropsy.cinesearchai.entity.UserEntity;

import java.util.Optional;

/**
 * Coordinates registration, authentication, and current-user lookup.
 */
public interface UserService {

    UserResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    Optional<UserEntity> findAuthenticatedUser();

    UserEntity getAuthenticatedUser();

    Optional<UserEntity> findByEmail(String email);
}