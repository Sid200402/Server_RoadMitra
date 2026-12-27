package com.logistics.loads.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateLoadRequest(
        @NotBlank String pickupState,
        @NotBlank String pickupDistrict,
        @NotBlank String pickupCity,
        String pickupLocality,
        @NotBlank String pickupAddress,
        double pickupLat,
        double pickupLng,
        @NotBlank String dropState,
        @NotBlank String dropDistrict,
        @NotBlank String dropCity,
        String dropLocality,
        @NotBlank String dropAddress,
        double dropLat,
        double dropLng,
        @NotBlank String goodsCategory,
        @NotBlank String goodsDescription,
        @NotNull BigDecimal goodsWeight,
        @NotBlank String weightUnit,
        @NotBlank String vehicleType,
        int numberOfVehicles,
        @NotNull LocalDate pickupDate,
        BigDecimal expectedFreight,
        String loadingType,
        String unloadingType,
        String specialInstructions
) {}
