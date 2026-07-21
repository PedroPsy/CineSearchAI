package com.pedropsy.cinesearchai.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private final JwtTokenProvider tokenProvider = new JwtTokenProvider(
            "ThisSecretHasAtLeastThirtyTwoCharacters!", 3600);

    @Test
    void generatedTokenIsValidAndContainsTheEmailSubject() {
        String token = tokenProvider.generateToken("ana@example.com");

        assertThat(tokenProvider.validateToken(token)).isTrue();
        assertThat(tokenProvider.getUsernameFromToken(token)).isEqualTo("ana@example.com");
        assertThat(tokenProvider.getExpirationInSeconds()).isEqualTo(3600);
    }

    @Test
    void malformedTokenIsInvalid() {
        assertThat(tokenProvider.validateToken("not-a-jwt")).isFalse();
    }
}
