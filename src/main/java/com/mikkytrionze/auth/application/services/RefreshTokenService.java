package com.mikkytrionze.auth.application.services;

import com.mikkytrionze.auth.application.dto.request.RefreshTokenRequest;
import com.mikkytrionze.auth.application.models.RefreshToken;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(Long userId);
    Boolean isTokenExpired(RefreshToken refreshToken);
    String getRefreshToken(RefreshTokenRequest refreshTokenRequest);
}
