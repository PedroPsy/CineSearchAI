package com.pedropsy.cinesearchai.controller;

import com.pedropsy.cinesearchai.dto.LoginRequest;
import com.pedropsy.cinesearchai.dto.LoginResponse;
import com.pedropsy.cinesearchai.dto.RegisterRequest;
import com.pedropsy.cinesearchai.dto.UserResponse;
import com.pedropsy.cinesearchai.service.UserService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthControllerTest {

    private final UserService userService = mock(UserService.class);
    private final AuthController controller = new AuthController(userService);

    @Test
    void registerReturnsCreatedUser() {
        RegisterRequest request = new RegisterRequest("Ana", "ana@example.com", "secret123");
        UserResponse user = new UserResponse(1L, "Ana", "ana@example.com");
        when(userService.register(request)).thenReturn(user);

        var response = controller.register(request);

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(user);
    }

    @Test
    void loginDelegatesToTheAuthenticationService() {
        LoginRequest request = new LoginRequest("ana@example.com", "secret123");
        LoginResponse login = new LoginResponse("jwt", "Bearer", 3600, new UserResponse(1L, "Ana", "ana@example.com"));
        when(userService.login(request)).thenReturn(login);

        assertThat(controller.login(request)).isEqualTo(login);
    }
}
