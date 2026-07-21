package com.pedropsy.cinesearchai.service.impl;

import com.pedropsy.cinesearchai.dto.LoginRequest;
import com.pedropsy.cinesearchai.dto.RegisterRequest;
import com.pedropsy.cinesearchai.entity.UserEntity;
import com.pedropsy.cinesearchai.exception.InvalidCredentialsException;
import com.pedropsy.cinesearchai.exception.UserAlreadyExistsException;
import com.pedropsy.cinesearchai.mapper.UserMapper;
import com.pedropsy.cinesearchai.repository.UserRepository;
import com.pedropsy.cinesearchai.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtTokenProvider tokenProvider = mock(JwtTokenProvider.class);
    private final UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, tokenProvider, new UserMapper());

    @Test
    void registerNormalizesEmailAndStoresOnlyABcryptHash() {
        when(userRepository.existsByEmailIgnoreCase("ana@example.com")).thenReturn(false);
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        var response = service.register(new RegisterRequest("Ana", " ANA@Example.com ", "secret123"));

        ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("ana@example.com");
        assertThat(captor.getValue().getPassword()).isNotEqualTo("secret123");
        assertThat(passwordEncoder.matches("secret123", captor.getValue().getPassword())).isTrue();
        assertThat(response.email()).isEqualTo("ana@example.com");
    }

    @Test
    void registerRejectsDuplicateEmailRegardlessOfCase() {
        when(userRepository.existsByEmailIgnoreCase("ana@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterRequest("Ana", "ANA@example.com", "secret123")))
                .isInstanceOf(UserAlreadyExistsException.class);
    }

    @Test
    void loginRejectsInvalidPassword() {
        UserEntity user = UserEntity.builder().email("ana@example.com")
                .password(passwordEncoder.encode("secret123")).enabled(true).build();
        when(userRepository.findByEmailIgnoreCase(eq("ana@example.com"))).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> service.login(new LoginRequest("ana@example.com", "wrong-pass")))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
