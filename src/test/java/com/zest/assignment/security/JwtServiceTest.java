package com.zest.assignment.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private JwtService jwtService;
    private static final String SECRET_KEY = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET_KEY, 900);
    }

    @Test
    @DisplayName("Should successfully generate and validate JWT token")
    void shouldGenerateAndValidateToken() {
        UserDetails userDetails = new User("admin", "password",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String token = jwtService.generateAccessToken(userDetails);

        assertNotNull(token);
        assertEquals("admin", jwtService.extractUsername(token));
        assertEquals("ROLE_ADMIN", jwtService.extractRole(token));
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    @DisplayName("Should return false for invalid user")
    void shouldReturnFalseForInvalidUser() {
        UserDetails userDetails1 = new User("user1", "password",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));
        UserDetails userDetails2 = new User("user2", "password",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));

        String token = jwtService.generateAccessToken(userDetails1);

        assertFalse(jwtService.isTokenValid(token, userDetails2));
    }

    @Test
    @DisplayName("Should detect expired token")
    void shouldDetectExpiredToken() {
        JwtService shortLivedJwtService = new JwtService(SECRET_KEY, -10);
        UserDetails userDetails = new User("admin", "password",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));

        String token = shortLivedJwtService.generateAccessToken(userDetails);

        assertTrue(shortLivedJwtService.isTokenExpired(token));
        assertFalse(shortLivedJwtService.isTokenValid(token, userDetails));
    }
}
