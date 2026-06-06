package com.mikkytrionze.auth.application.services;

import com.mikkytrionze.auth.application.dto.request.RefreshTokenRequest;
import com.mikkytrionze.auth.application.dto.request.SignInRequest;
import com.mikkytrionze.auth.application.dto.request.SignOutRequest;
import com.mikkytrionze.auth.application.dto.request.SignupRequest;

public interface AuthService {
    String authenticateUser(SignInRequest signInRequest);
    Boolean registerUser(SignupRequest signupRequest);
    Boolean logOutUser(SignOutRequest signOutRequest);
}
