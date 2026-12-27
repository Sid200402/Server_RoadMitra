package com.logistics.users.repository;

import com.logistics.users.entity.UserRole;
import com.logistics.users.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {
    List<UserRole> findByUserIdAndActiveTrue(UUID userId);
    Optional<UserRole> findByUserIdAndRole(UUID userId, RoleType role);
}
