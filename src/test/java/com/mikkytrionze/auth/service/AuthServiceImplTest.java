package com.mikkytrionze.auth.service;

import com.mikkytrionze.auth.application.dto.request.SignInRequest;
import com.mikkytrionze.auth.application.dto.request.SignupRequest;
import com.mikkytrionze.auth.application.models.User;
import com.mikkytrionze.auth.application.repositories.UserRepository;
import com.mikkytrionze.auth.application.security.JwtUtil;
import com.mikkytrionze.auth.application.services.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(authenticationManager, jwtUtil, userRepository, passwordEncoder);
    }

    @Test
    void authenticateUser_withValidCredentials_returnsToken() {
        String username = "test-user";
        String password = "test-password";
        String expectedToken = "jwt-token";

        SignInRequest request = SignInRequest.builder()
                .username(username)
                .password(password)
                .build();

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                username, password, Collections.emptyList());

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtUtil.generateToken(username)).thenReturn(expectedToken);

        String token = authService.authenticateUser(request);

        assertEquals(expectedToken, token);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtil).generateToken(username);
    }

    @Test
    void authenticateUser_withInvalidCredentials_throwsException() {
        SignInRequest request = SignInRequest.builder()
                .username("test-user")
                .password("wrong-password")
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> authService.authenticateUser(request));
    }

    @Test
    void registerUser_withNewUsername_returnsTrue() {
        String username = "new-user";
        String password = "Password123!";
        String encodedPassword = "encoded-password";

        SignupRequest request = SignupRequest.builder()
                .username(username)
                .password(password)
                .confirmPassword(password)
                .build();

        when(userRepository.existsByUsername(username)).thenReturn(false);
        when(passwordEncoder.encode(password)).thenReturn(encodedPassword);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Boolean result = authService.registerUser(request);

        assertTrue(result);
        verify(userRepository).existsByUsername(username);
        verify(passwordEncoder).encode(password);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerUser_withDuplicateUsername_returnsFalse() {
        String username = "existing-user";

        SignupRequest request = SignupRequest.builder()
                .username(username)
                .password("Password123!")
                .confirmPassword("Password123!")
                .build();

        when(userRepository.existsByUsername(username)).thenReturn(true);

        Boolean result = authService.registerUser(request);

        assertFalse(result);
        verify(userRepository).existsByUsername(username);
        verify(userRepository, never()).save(any());
    }
}
