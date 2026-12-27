package com.logistics.negotiations.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SubmitProposalRequest(
        @NotNull BigDecimal freightAmount,
        String proposedVehicle,
        @NotNull LocalDate pickupDate,
        String paymentTerms,
        String remarks,
        boolean counterProposal
) {}
