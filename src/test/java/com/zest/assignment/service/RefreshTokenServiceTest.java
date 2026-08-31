package com.zest.assignment.service;

import com.zest.assignment.entity.RefreshToken;
import com.zest.assignment.entity.Role;
import com.zest.assignment.entity.User;
import com.zest.assignment.exception.InvalidTokenException;
import com.zest.assignment.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private RefreshTokenService refreshTokenService;
    private User testUser;

    @BeforeEach
    void setUp() {
        refreshTokenService = new RefreshTokenService(refreshTokenRepository, 604800L);
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .password("encoded_pass")
                .role(Role.ROLE_USER)
                .createdOn(Instant.now())
                .build();
    }

    @Test
    @DisplayName("Should create valid refresh token")
    void shouldCreateRefreshToken() {
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RefreshToken token = refreshTokenService.createRefreshToken(testUser);

        assertNotNull(token);
        assertNotNull(token.getToken());
        assertEquals(testUser, token.getUser());
        assertFalse(token.isRevoked());
        assertTrue(token.getExpiryDate().isAfter(Instant.now()));
    }

    @Test
    @DisplayName("Should rotate active refresh token and revoke previous token")
    void shouldVerifyAndRotateRefreshToken() {
        RefreshToken oldToken = RefreshToken.builder()
                .id(10L)
                .token("old-token-uuid")
                .user(testUser)
                .expiryDate(Instant.now().plusSeconds(3600))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByToken("old-token-uuid")).thenReturn(Optional.of(oldToken));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RefreshToken newToken = refreshTokenService.verifyAndRotateRefreshToken("old-token-uuid");

        assertNotNull(newToken);
        assertTrue(oldToken.isRevoked());
        assertEquals(newToken.getToken(), oldToken.getReplacedBy());
        assertFalse(newToken.isRevoked());
    }

    @Test
    @DisplayName("Should detect revoked token reuse and invalidate all tokens for the user")
    void shouldDetectRevokedTokenReuse() {
        RefreshToken revokedToken = RefreshToken.builder()
                .id(10L)
                .token("revoked-token-uuid")
                .user(testUser)
                .expiryDate(Instant.now().plusSeconds(3600))
                .revoked(true)
                .build();

        when(refreshTokenRepository.findByToken("revoked-token-uuid")).thenReturn(Optional.of(revokedToken));

        InvalidTokenException exception = assertThrows(
                InvalidTokenException.class,
                () -> refreshTokenService.verifyAndRotateRefreshToken("revoked-token-uuid")
        );

        assertTrue(exception.getMessage().contains("Revoked refresh token reused"));
        verify(refreshTokenRepository).revokeAllValidTokensByUser(testUser);
    }

    @Test
    @DisplayName("Should reject expired refresh token")
    void shouldRejectExpiredToken() {
        RefreshToken expiredToken = RefreshToken.builder()
                .id(10L)
                .token("expired-token-uuid")
                .user(testUser)
                .expiryDate(Instant.now().minusSeconds(100))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByToken("expired-token-uuid")).thenReturn(Optional.of(expiredToken));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        InvalidTokenException exception = assertThrows(
                InvalidTokenException.class,
                () -> refreshTokenService.verifyAndRotateRefreshToken("expired-token-uuid")
        );

        assertTrue(exception.getMessage().contains("expired"));
        assertTrue(expiredToken.isRevoked());
    }

    @Test
    @DisplayName("Should revoke single token on logout")
    void shouldRevokeRefreshToken() {
        RefreshToken token = RefreshToken.builder()
                .id(10L)
                .token("token-to-revoke")
                .user(testUser)
                .expiryDate(Instant.now().plusSeconds(3600))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByToken("token-to-revoke")).thenReturn(Optional.of(token));

        refreshTokenService.revokeRefreshToken("token-to-revoke");

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        assertTrue(captor.getValue().isRevoked());
    }
}
