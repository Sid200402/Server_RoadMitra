package com.logistics.negotiations.entity;

import com.logistics.negotiations.enums.ProposalStatus;
import com.logistics.negotiations.enums.ProposalType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "negotiation_proposals")
@Getter
@Setter
public class NegotiationProposal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "negotiation_id", nullable = false)
    private UUID negotiationId;

    @Column(name = "proposed_by", nullable = false)
    private UUID proposedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "proposal_type", nullable = false, length = 20)
    private ProposalType proposalType;

    @Column(name = "freight_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal freightAmount;

    @Column(name = "proposed_vehicle")
    private String proposedVehicle;

    @Column(name = "pickup_date", nullable = false)
    private LocalDate pickupDate;

    @Column(name = "payment_terms")
    private String paymentTerms;

    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProposalStatus status = ProposalStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
