package com.logistics.users.entity;

import com.logistics.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "business_profiles")
@Getter
@Setter
public class BusinessProfile extends BaseEntity {

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "business_name", nullable = false, length = 200)
    private String businessName;

    @Column(name = "gst_number", length = 30)
    private String gstNumber;

    @Column(name = "pan_number", length = 20)
    private String panNumber;

    private String address;
    private String state;
    private String district;
    private String city;

    @Column(name = "verification_status", nullable = false, length = 30)
    private String verificationStatus = "PENDING";
}
