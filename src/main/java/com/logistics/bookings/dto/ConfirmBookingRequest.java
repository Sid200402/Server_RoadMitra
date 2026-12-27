package com.logistics.bookings.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ConfirmBookingRequest(@NotNull UUID negotiationId) {}
