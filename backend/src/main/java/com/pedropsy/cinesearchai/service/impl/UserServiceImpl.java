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
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.Locale;

/**
 * Default user service for registration and JWT-based authentication.
 */
@Service
@Slf4j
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
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new UserAlreadyExistsException("Email already in use");
        }

        UserEntity user = UserEntity.builder()
                .name(request.name())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .enabled(true)
                .build();

        return userMapper.toResponse(Objects.requireNonNull(userRepository.save(user)));
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmailIgnoreCase(normalizeEmail(request.email()))
            .filter(candidate -> Boolean.TRUE.equals(candidate.getEnabled()))
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPassword()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        String token = tokenProvider.generateToken(user);
        log.info("event=user_authenticated email={}", user.getEmail());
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
        return userRepository.findByEmailIgnoreCase(normalizeEmail(email));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
