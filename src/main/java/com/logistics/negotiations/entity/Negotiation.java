package com.logistics.negotiations.entity;

import com.logistics.common.entity.BaseEntity;
import com.logistics.negotiations.enums.NegotiationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "negotiations", uniqueConstraints = @UniqueConstraint(columnNames = {"load_id", "transporter_id"}))
@Getter
@Setter
public class Negotiation extends BaseEntity {

    @Column(name = "load_id", nullable = false)
    private UUID loadId;

    @Column(name = "shipper_id", nullable = false)
    private UUID shipperId;

    @Column(name = "transporter_id", nullable = false)
    private UUID transporterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NegotiationStatus status = NegotiationStatus.CONTACTED;

    @Column(name = "shipper_confirmed", nullable = false)
    private boolean shipperConfirmed = false;

    @Column(name = "transporter_confirmed", nullable = false)
    private boolean transporterConfirmed = false;

    @Column(name = "active_proposal_id")
    private UUID activeProposalId;
}
