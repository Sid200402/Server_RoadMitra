package com.logistics.auth.service;

import com.logistics.auth.dto.AuthResponse;
import com.logistics.auth.dto.OAuthLoginRequest;
import com.logistics.auth.dto.RegisterRequest;
import com.logistics.auth.dto.VerifyOtpRequest;

import java.util.Map;

public interface AuthService {
    Map<String, Object> register(RegisterRequest request);
    AuthResponse verifyOtp(VerifyOtpRequest request);
    AuthResponse oauthLogin(OAuthLoginRequest request);
}
