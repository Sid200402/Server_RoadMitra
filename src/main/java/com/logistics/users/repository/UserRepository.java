package com.logistics.users.repository;

import com.logistics.users.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByMobileNumber(String mobileNumber);
    Optional<User> findByOauthProviderAndOauthSubject(String oauthProvider, String oauthSubject);
    Optional<User> findByEmail(String email);
}
