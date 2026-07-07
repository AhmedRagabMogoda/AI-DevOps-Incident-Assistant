package com.ahmed.devopsassistant.module.auth.service;

import com.ahmed.devopsassistant.module.auth.dto.AuthResponse;
import com.ahmed.devopsassistant.module.auth.dto.LoginRequest;
import com.ahmed.devopsassistant.module.auth.dto.RefreshTokenRequest;
import com.ahmed.devopsassistant.module.auth.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(RefreshTokenRequest request);
}
