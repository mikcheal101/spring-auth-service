package com.mikkytrionze.auth.application.controllers;

import com.mikkytrionze.auth.application.dto.request.RefreshTokenRequest;
import com.mikkytrionze.auth.application.dto.request.SignInRequest;
import com.mikkytrionze.auth.application.dto.request.SignOutRequest;
import com.mikkytrionze.auth.application.dto.request.SignupRequest;
import com.mikkytrionze.auth.application.dto.response.SignInResponse;
import com.mikkytrionze.auth.application.exceptions.UserAlreadyExistsException;
import com.mikkytrionze.auth.application.services.AuthService;
import com.mikkytrionze.auth.application.services.RefreshTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/sign-in")
    public ResponseEntity<SignInResponse> authenticateUser(@RequestBody @Valid SignInRequest signInRequest) {
        SignInResponse response = authService.authenticateUser(signInRequest);
        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/sign-up")
    public ResponseEntity<Boolean> registerUser(@RequestBody @Valid SignupRequest signupRequest) {
        Boolean response = authService.registerUser(signupRequest);
        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<String> refreshToken(@RequestBody @Valid RefreshTokenRequest refreshTokenRequest) {
        String token = refreshTokenService.getRefreshToken(refreshTokenRequest);
        return ResponseEntity.ok().body(token);
    }

    @PostMapping("/sign-out")
    public ResponseEntity<Boolean> signOutUser(@RequestBody @Valid SignOutRequest signoutRequest) {
        Boolean loggedOutSuccessfully = authService.logOutUser(signoutRequest);
        return ResponseEntity.ok().body(loggedOutSuccessfully);
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<String> handleUserAlreadyExists(UserAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }
}
