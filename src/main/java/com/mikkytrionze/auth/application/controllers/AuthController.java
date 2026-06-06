package com.mikkytrionze.auth.application.controllers;

import com.mikkytrionze.auth.application.dto.request.SignInRequest;
import com.mikkytrionze.auth.application.dto.request.SignupRequest;
import com.mikkytrionze.auth.application.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/sign-in")
    public ResponseEntity<String> authenticateUser(@RequestBody @Valid SignInRequest signInRequest) {
        String response = authService.authenticateUser(signInRequest);
        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/sign-up")
    public ResponseEntity<Boolean> registerUser(@RequestBody @Valid SignupRequest signupRequest) {
        Boolean response = authService.registerUser(signupRequest);
        return ResponseEntity.ok().body(response);
    }
}
