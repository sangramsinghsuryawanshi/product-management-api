package com.zest.assignment.service;

import com.zest.assignment.entity.RefreshToken;
import com.zest.assignment.entity.User;
import com.zest.assignment.exception.InvalidTokenException;
import com.zest.assignment.repository.RefreshTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshTokenExpirationSeconds;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${app.jwt.refresh-token-expiration-seconds:604800}") long refreshTokenExpirationSeconds
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenExpirationSeconds = refreshTokenExpirationSeconds;
    }

    @Transactional
    public RefreshToken createRefreshToken(User user) {
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusSeconds(refreshTokenExpirationSeconds))
                .revoked(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public RefreshToken verifyAndRotateRefreshToken(String tokenString) {
        RefreshToken token = refreshTokenRepository.findByToken(tokenString)
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

        // Refresh Token Reuse Detection:
        // If a revoked token is used, it indicates a compromised token or replay attack.
        // For maximum security, invalidate all active tokens for this user immediately.
        if (token.isRevoked()) {
            log.warn("Security Alert: Revoked refresh token reuse detected for user: {}", token.getUser().getUsername());
            refreshTokenRepository.revokeAllValidTokensByUser(token.getUser());
            throw new InvalidTokenException("Revoked refresh token reused. All sessions terminated for security.");
        }

        if (token.isExpired()) {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
            throw new InvalidTokenException("Refresh token has expired");
        }

        // Revoke the old token and link it to the newly created replacement token
        RefreshToken newRefreshToken = createRefreshToken(token.getUser());
        token.setRevoked(true);
        token.setReplacedBy(newRefreshToken.getToken());
        refreshTokenRepository.save(token);

        return newRefreshToken;
    }

    @Transactional
    public void revokeRefreshToken(String tokenString) {
        refreshTokenRepository.findByToken(tokenString).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
            log.info("Refresh token revoked for user: {}", token.getUser().getUsername());
        });
    }

    @Transactional
    public void revokeAllUserTokens(User user) {
        refreshTokenRepository.revokeAllValidTokensByUser(user);
    }
}
