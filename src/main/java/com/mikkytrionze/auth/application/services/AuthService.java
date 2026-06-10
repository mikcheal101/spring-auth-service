package com.mikkytrionze.auth.application.services;

import com.mikkytrionze.auth.application.dto.request.SignInRequest;
import com.mikkytrionze.auth.application.dto.request.SignOutRequest;
import com.mikkytrionze.auth.application.dto.request.SignupRequest;
import com.mikkytrionze.auth.application.dto.response.SignInResponse;

public interface AuthService {
    SignInResponse authenticateUser(SignInRequest signInRequest);
    Boolean registerUser(SignupRequest signupRequest);
    Boolean logOutUser(SignOutRequest signOutRequest);
}
