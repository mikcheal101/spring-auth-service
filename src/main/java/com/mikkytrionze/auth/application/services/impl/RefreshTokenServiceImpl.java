package com.mikkytrionze.auth.application.services.impl;

import com.mikkytrionze.auth.application.dto.request.RefreshTokenRequest;
import com.mikkytrionze.auth.application.models.RefreshToken;
import com.mikkytrionze.auth.application.models.User;
import com.mikkytrionze.auth.application.repositories.RefreshTokenRepository;
import com.mikkytrionze.auth.application.repositories.UserRepository;
import com.mikkytrionze.auth.application.security.JwtUtil;
import com.mikkytrionze.auth.application.services.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContextException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    @Value("${jwt.refreshExpiration}")
    private Long refreshExpirationMs;

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;

    @Override
    public RefreshToken createRefreshToken(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .expiryDate(Instant.now().plusMillis(refreshExpirationMs))
                .token(jwtUtil.generateToken(user.getUsername(), refreshExpirationMs, "refresh"))
                .build();
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public Boolean isTokenExpired(RefreshToken refreshToken) {
        return refreshToken.getExpiryDate().isBefore(Instant.now());
    }

    @Override
    public String getRefreshToken(RefreshTokenRequest refreshTokenRequest) {
        String requestToken = refreshTokenRequest.getPayload().get("refreshToken");
        return refreshTokenRepository.findByToken(requestToken)
                .map(token -> {
                    if (isTokenExpired(token)) {
                        refreshTokenRepository.delete(token);
                        log.error("Token expired!");
                        throw new ApplicationContextException("Token expired!");
                    }
                    return jwtUtil.generateToken(token.getUser().getUsername());
                })
                .orElseThrow(() -> {
                    log.error("Invalid refresh token!");
                    return new ApplicationContextException("Token expired!");
                });
    }
}
