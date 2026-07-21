package com.pedropsy.cinesearchai.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class JwtAuthenticationFilterTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void invalidBearerTokenReturnsStandardUnauthorizedResponse() throws Exception {
        JwtTokenProvider tokenProvider = new JwtTokenProvider("ThisSecretHasAtLeastThirtyTwoCharacters!", 3600);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                tokenProvider, mock(UserDetailsService.class), new JwtAuthenticationEntryPoint(new com.fasterxml.jackson.databind.ObjectMapper()));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/favorites");
        request.addHeader("Authorization", "Bearer invalid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (ignoredRequest, ignoredResponse) -> {
            throw new AssertionError("The chain must not run for an invalid token");
        });

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("Invalid or expired token");
    }
}
