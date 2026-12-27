package com.logistics.auth.dto;

import com.logistics.users.entity.User;

import java.util.List;

public record AuthResponse(
        String accessToken,
        boolean profileCompleted,
        User user,
        List<String> roles
) {}
