package com.logistics.users.dto;

import com.logistics.users.entity.User;
import com.logistics.users.enums.RoleType;

import java.util.List;

public record UserProfileResponse(User user, List<RoleType> roles) {}
