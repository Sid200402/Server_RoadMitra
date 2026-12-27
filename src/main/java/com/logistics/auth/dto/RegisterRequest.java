package com.logistics.auth.dto;

import com.logistics.users.enums.RoleType;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        @NotBlank String mobileNumber,
        String fullName,
        RoleType initialRole
) {}
