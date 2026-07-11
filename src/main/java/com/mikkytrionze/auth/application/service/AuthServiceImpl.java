package com.mikkytrionze.auth.application.service;

import com.mikkytrionze.auth.api.request.SignInRequest;
import com.mikkytrionze.auth.api.request.SignOutRequest;
import com.mikkytrionze.auth.api.request.SignupRequest;
import com.mikkytrionze.auth.api.response.SignInResponse;
import com.mikkytrionze.auth.application.exception.UserAlreadyExistsException;
import com.mikkytrionze.auth.domain.model.RefreshToken;
import com.mikkytrionze.auth.domain.model.User;
import com.mikkytrionze.auth.domain.repository.RefreshTokenRepository;
import com.mikkytrionze.auth.domain.repository.UserRepository;
import com.mikkytrionze.auth.infrastructure.security.JwtUtil;
import com.mikkytrionze.auth.domain.service.AuthService;
import com.mikkytrionze.auth.domain.service.RefreshTokenService;
import com.mikkytrionze.auth.domain.service.TokenBlacklistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenBlacklistService tokenBlacklistService;
    private final RefreshTokenService refreshTokenService;

    @Override
    public SignInResponse authenticateUser(SignInRequest signInRequest) {
        UserDetails userDetails = (UserDetails) authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        signInRequest.getUsername(),
                        signInRequest.getPassword()
                )
        ).getPrincipal();
        if (Objects.isNull(userDetails.getUsername())) {
            return null;
        }

        return SignInResponse.builder()
                .token(jwtUtil.generateTokenUsingUserDetails(userDetails))
                .refreshToken(refreshTokenService.createRefreshToken(userDetails.getUsername()).getToken())
                .build();
    }

    @Override
    public Boolean registerUser(SignupRequest signupRequest) {
        if (userRepository.existsByUsername(signupRequest.getUsername())) {
            log.error("Username already taken: {}", signupRequest.getUsername());
            throw new UserAlreadyExistsException("Username already taken: " + signupRequest.getUsername());
        }

        User user = User.builder()
                .username(signupRequest.getUsername())
                .password(passwordEncoder.encode(signupRequest.getPassword()))
                .build();
        userRepository.save(user);
        return true;
    }

    @Override
    public Boolean logOutUser(SignOutRequest signOutRequest) {
        if (signOutRequest.getAccessToken() != null && !signOutRequest.getAccessToken().isBlank()) {
            try {
                String jti = jwtUtil.getTokenIdFromToken(signOutRequest.getAccessToken());
                long ttlMs = jwtUtil.getExpirationFromToken(signOutRequest.getAccessToken());
                if (ttlMs > 0) {
                    tokenBlacklistService.blacklist(jti, ttlMs);
                }
            } catch (Exception e) {
                log.warn("Failed to blacklist access token on logout: {}", e.getMessage());
            }
        }
        Optional<RefreshToken> refreshToken = refreshTokenRepository.findByToken(signOutRequest.getRefreshToken());
        if (refreshToken.isPresent()) {
            refreshTokenRepository.delete(refreshToken.get());
            return true;
        }
        log.warn("No refresh token found for logout: {}", signOutRequest.getRefreshToken());
        return false;
    }
}
