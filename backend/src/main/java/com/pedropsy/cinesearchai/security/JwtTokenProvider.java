package com.pedropsy.cinesearchai.security;

import com.pedropsy.cinesearchai.entity.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Objects;

/**
 * Generates and validates stateless JWT access tokens.
 */
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long expirationSeconds;

    public JwtTokenProvider(@Value("${cinesearch.jwt.secret}") String secret,
                            @Value("${cinesearch.jwt.expiration-seconds:3600}") long expirationSeconds) {
        this.secretKey = buildSecretKey(secret);
        this.expirationSeconds = expirationSeconds;
    }

    public String generateToken(UserEntity user) {
        return generateToken(user.getEmail());
    }

    public String generateToken(UserDetails userDetails) {
        return generateToken(userDetails.getUsername());
    }

    public String generateToken(String subject) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(expirationSeconds);
        return Jwts.builder()
                .subject(subject)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(secretKey)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Claims claims = parseClaims(token);
            return claims.getSubject() != null && claims.getExpiration().after(new Date());
        } catch (Exception exception) {
            return false;
        }
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        return validateToken(token) && Objects.equals(getUsernameFromToken(token), userDetails.getUsername());
    }

    public long getExpirationInSeconds() {
        return expirationSeconds;
    }

    public Duration getExpiration() {
        return Duration.ofSeconds(expirationSeconds);
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
            .verifyWith(secretKey)
                .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    private SecretKey buildSecretKey(String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length >= 32) {
            return Keys.hmacShaKeyFor(bytes);
        }

        byte[] decoded = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(decoded);
    }
}