package com.logistics.auth.dto;

import com.logistics.users.enums.OAuthProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OAuthLoginRequest(
        @NotNull OAuthProvider provider,
        @NotBlank String idToken,
        String email,
        String fullName,
        String subject
) {}
