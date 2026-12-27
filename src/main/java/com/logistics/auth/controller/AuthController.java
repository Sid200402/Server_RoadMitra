package com.logistics.auth.controller;

import com.logistics.auth.dto.AuthResponse;
import com.logistics.auth.dto.OAuthLoginRequest;
import com.logistics.auth.dto.RegisterRequest;
import com.logistics.auth.dto.VerifyOtpRequest;
import com.logistics.auth.service.AuthService;
import com.logistics.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@Valid @RequestBody RegisterRequest req) {
        return ApiResponse.ok("OTP sent to " + req.mobileNumber(), authService.register(req));
    }

    @PostMapping("/verify-otp")
    public ApiResponse<AuthResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest req) {
        return ApiResponse.ok("Authenticated", authService.verifyOtp(req));
    }

    @PostMapping("/oauth")
    public ApiResponse<AuthResponse> oauthLogin(@Valid @RequestBody OAuthLoginRequest req) {
        return ApiResponse.ok("OAuth authenticated", authService.oauthLogin(req));
    }
}
