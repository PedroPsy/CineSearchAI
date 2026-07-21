package com.pedropsy.cinesearchai.service.impl;

import com.pedropsy.cinesearchai.dto.LoginRequest;
import com.pedropsy.cinesearchai.dto.LoginResponse;
import com.pedropsy.cinesearchai.dto.RegisterRequest;
import com.pedropsy.cinesearchai.dto.UserResponse;
import com.pedropsy.cinesearchai.entity.Role;
import com.pedropsy.cinesearchai.entity.UserEntity;
import com.pedropsy.cinesearchai.exception.InvalidCredentialsException;
import com.pedropsy.cinesearchai.exception.UserAlreadyExistsException;
import com.pedropsy.cinesearchai.mapper.UserMapper;
import com.pedropsy.cinesearchai.repository.UserRepository;
import com.pedropsy.cinesearchai.security.JwtTokenProvider;
import com.pedropsy.cinesearchai.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Objects;

/**
 * Default user service for registration and JWT-based authentication.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final UserMapper userMapper;

    @Override
    @Transactional
    @SuppressWarnings("null")
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException("Email already in use");
        }

        UserEntity user = UserEntity.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .enabled(true)
                .build();

        return userMapper.toResponse(Objects.requireNonNull(userRepository.save(user)));
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(request.email())
            .filter(candidate -> Boolean.TRUE.equals(candidate.getEnabled()))
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPassword()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        String token = tokenProvider.generateToken(user);
        return new LoginResponse(token, "Bearer", tokenProvider.getExpirationInSeconds(), userMapper.toResponse(user));
    }

    @Override
    public Optional<UserEntity> findAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return findByEmail(userDetails.getUsername());
        }

        return Optional.empty();
    }

    @Override
    public UserEntity getAuthenticatedUser() {
        return findAuthenticatedUser().orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Authenticated user not found"));
    }

    @Override
    public Optional<UserEntity> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}