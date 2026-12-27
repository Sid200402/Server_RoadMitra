package com.logistics.users.service.impl;

import com.logistics.auth.dto.AuthResponse;
import com.logistics.auth.security.JwtService;
import com.logistics.users.dto.CompleteRegistrationRequest;
import com.logistics.users.dto.UserProfileResponse;
import com.logistics.users.entity.BusinessProfile;
import com.logistics.users.entity.User;
import com.logistics.users.entity.UserRole;
import com.logistics.users.enums.RoleType;
import com.logistics.users.repository.BusinessProfileRepository;
import com.logistics.users.repository.UserRepository;
import com.logistics.users.repository.UserRoleRepository;
import com.logistics.users.service.UserService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private final JwtService jwtService;
    private final EntityManager entityManager;

    @Override
    public UserProfileResponse getProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<RoleType> roles = userRoleRepository.findByUserIdAndActiveTrue(userId).stream()
                .map(UserRole::getRole)
                .toList();
        return new UserProfileResponse(user, roles);
    }

    @Override
    @Transactional
    public UserRole activateRole(UUID userId, RoleType role) {
        UserRole userRole = userRoleRepository.findByUserIdAndRole(userId, role)
                .orElseGet(() -> {
                    UserRole ur = new UserRole();
                    ur.setUserId(userId);
                    ur.setRole(role);
                    return ur;
                });
        userRole.setActive(true);
        return userRoleRepository.save(userRole);
    }

    @Override
    @Transactional
    public AuthResponse completeRegistration(UUID userId, CompleteRegistrationRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setFullName(req.fullName());
        user.setMobileNumber(req.mobileNumber());
        if (req.email() != null && !req.email().isBlank()) {
            user.setEmail(req.email());
        }
        user.setProfileCompleted(true);
        user = userRepository.save(user);

        for (RoleType role : req.roles()) {
            activateRole(userId, role);
        }

        if (req.roles().contains(RoleType.SHIPPER) && req.businessProfile() != null) {
            var bpInput = req.businessProfile();
            BusinessProfile bp = businessProfileRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        BusinessProfile b = new BusinessProfile();
                        b.setUserId(userId);
                        return b;
                    });
            bp.setBusinessName(bpInput.businessName());
            bp.setGstNumber(bpInput.gstNumber());
            bp.setPanNumber(bpInput.panNumber());
            bp.setAddress(bpInput.address());
            bp.setState(bpInput.state());
            bp.setDistrict(bpInput.district());
            bp.setCity(bpInput.city());
            businessProfileRepository.save(bp);
        }

        if (req.roles().contains(RoleType.TRANSPORTER) && req.transporterProfile() != null) {
            var tp = req.transporterProfile();
            int radius = tp.defaultRadiusKm() != null ? tp.defaultRadiusKm() : 50;
            entityManager.createNativeQuery("""
                    INSERT INTO transporter_profiles (
                        id, user_id, company_name, operating_state, operating_district, operating_city,
                        operating_locality, operating_address, operating_lat, operating_lng, operating_point, default_radius_km
                    ) VALUES (
                        :id, :userId, :companyName, :state, :district, :city,
                        :locality, :address, :lat, :lng, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :radius
                    )
                    ON CONFLICT (user_id) DO UPDATE SET
                        company_name = EXCLUDED.company_name,
                        operating_state = EXCLUDED.operating_state,
                        operating_district = EXCLUDED.operating_district,
                        operating_city = EXCLUDED.operating_city,
                        operating_locality = EXCLUDED.operating_locality,
                        operating_address = EXCLUDED.operating_address,
                        operating_lat = EXCLUDED.operating_lat,
                        operating_lng = EXCLUDED.operating_lng,
                        operating_point = EXCLUDED.operating_point,
                        default_radius_km = EXCLUDED.default_radius_km,
                        updated_at = NOW()
                    """)
                    .setParameter("id", UUID.randomUUID())
                    .setParameter("userId", userId)
                    .setParameter("companyName", tp.companyName())
                    .setParameter("state", tp.operatingState())
                    .setParameter("district", tp.operatingDistrict())
                    .setParameter("city", tp.operatingCity())
                    .setParameter("locality", tp.operatingLocality())
                    .setParameter("address", tp.operatingAddress())
                    .setParameter("lat", tp.operatingLat())
                    .setParameter("lng", tp.operatingLng())
                    .setParameter("radius", radius)
                    .executeUpdate();
        }

        List<String> activeRoles = userRoleRepository.findByUserIdAndActiveTrue(userId).stream()
                .map(ur -> ur.getRole().name())
                .toList();
        String refreshedToken = jwtService.generateAccessToken(userId, activeRoles);

        return new AuthResponse(refreshedToken, true, user, activeRoles);
    }
}
