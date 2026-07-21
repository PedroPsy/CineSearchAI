package com.pedropsy.cinesearchai.controller;

import com.pedropsy.cinesearchai.dto.UserResponse;
import com.pedropsy.cinesearchai.mapper.UserMapper;
import com.pedropsy.cinesearchai.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes the authenticated user's profile.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping({"/users", "/api/v1/users"})
@Tag(name = "Users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping("/me")
    @Operation(summary = "Return the authenticated user")
    public UserResponse me() {
        return userMapper.toResponse(userService.getAuthenticatedUser());
    }
}