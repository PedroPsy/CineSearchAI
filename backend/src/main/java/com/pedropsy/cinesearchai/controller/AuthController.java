package com.pedropsy.cinesearchai.controller;

import com.pedropsy.cinesearchai.dto.LoginRequest;
import com.pedropsy.cinesearchai.dto.LoginResponse;
import com.pedropsy.cinesearchai.dto.RegisterRequest;
import com.pedropsy.cinesearchai.dto.UserResponse;
import com.pedropsy.cinesearchai.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public authentication endpoints for user registration and login.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping({"/auth", "/api/v1/auth"})
@Tag(name = "Auth")
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate a user and issue a JWT")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }
}