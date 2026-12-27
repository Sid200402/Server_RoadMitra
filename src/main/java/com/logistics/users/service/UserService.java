package com.logistics.users.service;

import com.logistics.auth.dto.AuthResponse;
import com.logistics.users.dto.CompleteRegistrationRequest;
import com.logistics.users.dto.UserProfileResponse;
import com.logistics.users.entity.UserRole;
import com.logistics.users.enums.RoleType;

import java.util.UUID;

public interface UserService {
    UserProfileResponse getProfile(UUID userId);
    UserRole activateRole(UUID userId, RoleType role);
    AuthResponse completeRegistration(UUID userId, CompleteRegistrationRequest request);
}
