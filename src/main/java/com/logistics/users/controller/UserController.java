package com.logistics.users.controller;

import com.logistics.auth.dto.AuthResponse;
import com.logistics.common.dto.ApiResponse;
import com.logistics.users.dto.ActivateRoleRequest;
import com.logistics.users.dto.CompleteRegistrationRequest;
import com.logistics.users.dto.UserProfileResponse;
import com.logistics.users.entity.UserRole;
import com.logistics.users.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> me(@AuthenticationPrincipal UUID userId) {
        return ApiResponse.ok(userService.getProfile(userId));
    }

    @PostMapping("/roles")
    public ApiResponse<UserRole> activateRole(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody ActivateRoleRequest request
    ) {
        return ApiResponse.ok("Role activated", userService.activateRole(userId, request.role()));
    }

    @PostMapping("/complete-registration")
    public ApiResponse<AuthResponse> completeRegistration(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody CompleteRegistrationRequest request
    ) {
        return ApiResponse.ok("Registration completed", userService.completeRegistration(userId, request));
    }
}
