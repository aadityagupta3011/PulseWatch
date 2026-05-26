package com.pulsewatch.api.service;

import com.pulsewatch.api.entity.RefreshToken;
import com.pulsewatch.api.entity.User;
import com.pulsewatch.api.exception.AuthenticationException;
import com.pulsewatch.api.repository.RefreshTokenRepository;
import com.pulsewatch.api.security.JwtProperties;
import com.pulsewatch.api.util.TokenHashing;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;

    @Transactional
    public String rotateFor(User user) {
        refreshTokenRepository.revokeAllForUser(user.getId());
        String rawToken = generateToken();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(TokenHashing.sha256(rawToken));
        refreshToken.setExpiresAt(Instant.now().plusSeconds(jwtProperties.refreshTokenExpirationDays() * 86400));
        refreshTokenRepository.save(refreshToken);
        return rawToken;
    }

    @Transactional
    public User consumeAndRotate(String rawToken) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(TokenHashing.sha256(rawToken))
                .orElseThrow(() -> new AuthenticationException("Invalid refresh token"));

        if (refreshToken.isRevoked() || refreshToken.isExpired()) {
            throw new AuthenticationException("Refresh token is no longer valid");
        }

        refreshToken.setRevoked(true);
        refreshToken.setRevokedAt(Instant.now());
        return refreshToken.getUser();
    }

    @Transactional
    public void revoke(String rawToken) {
        refreshTokenRepository.findByTokenHash(TokenHashing.sha256(rawToken)).ifPresent(refreshToken -> {
            refreshToken.setRevoked(true);
            refreshToken.setRevokedAt(Instant.now());
        });
    }

    private String generateToken() {
        byte[] bytes = new byte[64];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
