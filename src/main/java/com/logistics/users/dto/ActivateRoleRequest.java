package com.logistics.users.dto;

import com.logistics.users.enums.RoleType;
import jakarta.validation.constraints.NotNull;

public record ActivateRoleRequest(@NotNull RoleType role) {}
