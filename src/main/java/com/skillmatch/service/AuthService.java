package com.skillmatch.service;

import com.skillmatch.dto.request.LoginRequest;
import com.skillmatch.dto.request.RefreshTokenRequest;
import com.skillmatch.dto.request.RegisterRequest;
import com.skillmatch.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(RefreshTokenRequest request);
    void logout(Long userId);
}
