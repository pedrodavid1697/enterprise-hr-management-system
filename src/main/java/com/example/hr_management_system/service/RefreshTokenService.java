package com.example.hr_management_system.service;

import com.example.hr_management_system.entity.RefreshToken;
import com.example.hr_management_system.entity.User;
import com.example.hr_management_system.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository repository;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.security.jwt.refresh-expiration}")
    private Long refreshExpiration;

    public RefreshTokenService(RefreshTokenRepository repository) {
        this.repository = repository;
    }

    public String generateRawToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    public String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8) );

            return HexFormat.of().formatHex(hashedBytes);
        } catch(Exception ex) {
            throw new IllegalStateException("Unable to hash refresh token", ex);
        }
    }

    @Transactional
    public String createRefreshToken(
            User user,
            UUID familyId) {
        String rawToken = generateRawToken();

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setTokenFamilyId(familyId);
        refreshToken.setExpiresAt(LocalDateTime.now().plusSeconds(refreshExpiration));
        refreshToken.setRevoked(false);
        repository.save(refreshToken);

        return rawToken;
    }

    @Transactional
    public RefreshToken validateAndLock(String rawToken) {
        String tokenHash = hashToken(rawToken);

        RefreshToken token = repository.findByTokenHashForUpdate(tokenHash).orElse(null);

        if(token == null) {
            return null;
        }
        return token;
    }

}
