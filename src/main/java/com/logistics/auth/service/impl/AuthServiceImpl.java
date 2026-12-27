package com.logistics.auth.service.impl;

import com.logistics.auth.dto.AuthResponse;
import com.logistics.auth.dto.OAuthLoginRequest;
import com.logistics.auth.dto.RegisterRequest;
import com.logistics.auth.dto.VerifyOtpRequest;
import com.logistics.auth.security.JwtService;
import com.logistics.auth.service.AuthService;
import com.logistics.users.entity.User;
import com.logistics.users.entity.UserRole;
import com.logistics.users.enums.RoleType;
import com.logistics.users.repository.UserRepository;
import com.logistics.users.repository.UserRoleRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final JwtService jwtService;

    @Override
    @Transactional
    public Map<String, Object> register(RegisterRequest req) {
        User user = userRepository.findByMobileNumber(req.mobileNumber())
                .orElseGet(() -> {
                    User u = new User();
                    u.setMobileNumber(req.mobileNumber());
                    u.setFullName(req.fullName());
                    return userRepository.save(u);
                });

        RoleType role = req.initialRole() != null ? req.initialRole() : RoleType.SHIPPER;
        if (userRoleRepository.findByUserIdAndRole(user.getId(), role).isEmpty()) {
            UserRole ur = new UserRole();
            ur.setUserId(user.getId());
            ur.setRole(role);
            userRoleRepository.save(ur);
        }

        return Map.of(
                "userId", user.getId(),
                "mobileNumber", user.getMobileNumber()
        );
    }

    @Override
    public AuthResponse verifyOtp(VerifyOtpRequest req) {
        User user = userRepository.findByMobileNumber(req.mobileNumber())
                .orElseThrow(() -> new IllegalArgumentException("Mobile number not registered"));

        if (!"123456".equals(req.otp())) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        List<String> roles = userRoleRepository.findByUserIdAndActiveTrue(user.getId()).stream()
                .map(ur -> ur.getRole().name())
                .toList();

        String accessToken = jwtService.generateAccessToken(user.getId(), roles);
        return new AuthResponse(accessToken, user.isProfileCompleted(), user, roles);
    }

    @Override
    @Transactional
    public AuthResponse oauthLogin(OAuthLoginRequest req) {
        // In production, verify req.idToken() with Google/Apple OAuth2 public keys or tokeninfo endpoint
        String provider = req.provider().name();
        String subject = (req.subject() != null && !req.subject().isBlank())
                ? req.subject()
                : req.idToken();

        User user = userRepository.findByOauthProviderAndOauthSubject(provider, subject)
                .or(() -> req.email() != null ? userRepository.findByEmail(req.email()) : java.util.Optional.empty())
                .orElseGet(() -> {
                    User u = new User();
                    u.setOauthProvider(provider);
                    u.setOauthSubject(subject);
                    u.setEmail(req.email());
                    u.setFullName(req.fullName());
                    u.setProfileCompleted(false);
                    return userRepository.save(u);
                });

        List<String> roles = userRoleRepository.findByUserIdAndActiveTrue(user.getId()).stream()
                .map(ur -> ur.getRole().name())
                .toList();

        String accessToken = jwtService.generateAccessToken(user.getId(), roles);
        return new AuthResponse(accessToken, user.isProfileCompleted(), user, roles);
    }
}
