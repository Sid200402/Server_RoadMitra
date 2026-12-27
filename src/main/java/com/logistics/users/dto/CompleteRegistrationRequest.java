package com.logistics.users.dto;

import com.logistics.users.enums.RoleType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CompleteRegistrationRequest(
        @NotBlank String fullName,
        @NotBlank String mobileNumber,
        String email,
        @NotEmpty List<RoleType> roles,
        @Valid BusinessProfileInput businessProfile,
        @Valid TransporterProfileInput transporterProfile
) {
    public record BusinessProfileInput(
            @NotBlank String businessName,
            String gstNumber,
            String panNumber,
            @NotBlank String address,
            @NotBlank String state,
            @NotBlank String district,
            @NotBlank String city
    ) {}

    public record TransporterProfileInput(
            @NotBlank String companyName,
            @NotBlank String operatingState,
            String operatingDistrict,
            @NotBlank String operatingCity,
            String operatingLocality,
            String operatingAddress,
            double operatingLat,
            double operatingLng,
            Integer defaultRadiusKm
    ) {}
}
