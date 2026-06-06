package com.mikkytrionze.auth.application.services;

import com.mikkytrionze.auth.application.dto.request.SignInRequest;
import com.mikkytrionze.auth.application.dto.request.SignupRequest;

public interface AuthService {
    String authenticateUser(SignInRequest signInRequest);
    Boolean registerUser(SignupRequest signupRequest);
}
