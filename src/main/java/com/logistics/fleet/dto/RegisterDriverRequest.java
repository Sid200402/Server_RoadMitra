package com.logistics.fleet.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterDriverRequest(
        @NotBlank String fullName,
        @NotBlank String mobileNumber,
        @NotBlank String drivingLicenceNumber
) {}
