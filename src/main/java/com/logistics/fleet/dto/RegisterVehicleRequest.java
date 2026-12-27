package com.logistics.fleet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RegisterVehicleRequest(
        @NotBlank String registrationNumber,
        @NotBlank String vehicleType,
        @NotNull BigDecimal payloadCapacityTons,
        Integer numberOfTyres,
        String vehicleModel,
        String fuelType
) {}
