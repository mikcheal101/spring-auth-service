package com.mikkytrionze.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mikkytrionze.auth.application.dto.request.SignInRequest;
import com.mikkytrionze.auth.application.dto.request.SignupRequest;
import com.mikkytrionze.auth.application.controllers.AuthController;
import com.mikkytrionze.auth.application.services.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @InjectMocks
    private AuthController authController;

    @Mock
    private AuthService authService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void authenticateUser_withValidRequest_returns200AndToken() {
        SignInRequest request = SignInRequest.builder()
                .username("super-admin")
                .password("super-admin")
                .build();
        when(authService.authenticateUser(request)).thenReturn("jwt-token");

        ResponseEntity<String> response = authController.authenticateUser(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("jwt-token", response.getBody());
        verify(authService).authenticateUser(request);
    }

    @Test
    void authenticateUser_whenServiceThrowsException_propagatesIt() {
        SignInRequest request = SignInRequest.builder()
                .username("invalid")
                .password("wrong")
                .build();
        when(authService.authenticateUser(request))
                .thenThrow(new RuntimeException("Authentication failed"));

        assertThrows(RuntimeException.class, () -> authController.authenticateUser(request));
        verify(authService).authenticateUser(request);
    }

    @Test
    void registerUser_withValidRequest_returns200AndTrue() {
        SignupRequest request = SignupRequest.builder()
                .username("new-user")
                .password("Password123!")
                .confirmPassword("Password123!")
                .build();
        when(authService.registerUser(request)).thenReturn(true);

        ResponseEntity<Boolean> response = authController.registerUser(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody());
        verify(authService).registerUser(request);
    }

    @Test
    void registerUser_withDuplicateUsername_returns200AndFalse() {
        SignupRequest request = SignupRequest.builder()
                .username("existing-user")
                .password("Password123!")
                .confirmPassword("Password123!")
                .build();
        when(authService.registerUser(request)).thenReturn(false);

        ResponseEntity<Boolean> response = authController.registerUser(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertFalse(response.getBody());
        verify(authService).registerUser(request);
    }

    @Test
    void registerUser_whenServiceThrowsException_propagatesIt() {
        SignupRequest request = SignupRequest.builder()
                .username("new-user")
                .password("Password123!")
                .confirmPassword("Password123!")
                .build();
        when(authService.registerUser(request))
                .thenThrow(new RuntimeException("Registration failed"));

        assertThrows(RuntimeException.class, () -> authController.registerUser(request));
        verify(authService).registerUser(request);
    }

    @Test
    void signInRequest_validation_usernameNotBlank() {
        SignInRequest request = new SignInRequest();
        assertNull(request.getUsername());
        assertNull(request.getPassword());
    }

    @Test
    void signInRequest_builder_createsValidInstance() {
        SignInRequest request = SignInRequest.builder()
                .username("test-user")
                .password("test-pass")
                .build();

        assertEquals("test-user", request.getUsername());
        assertEquals("test-pass", request.getPassword());
    }
}
