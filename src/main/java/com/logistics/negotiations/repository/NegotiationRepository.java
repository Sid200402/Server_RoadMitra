package com.logistics.negotiations.repository;

import com.logistics.negotiations.entity.Negotiation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NegotiationRepository extends JpaRepository<Negotiation, UUID> {
    Optional<Negotiation> findByLoadIdAndTransporterId(UUID loadId, UUID transporterId);
    List<Negotiation> findByLoadIdAndIdNot(UUID loadId, UUID excludedId);
    List<Negotiation> findByShipperIdOrTransporterIdOrderByUpdatedAtDesc(UUID shipperId, UUID transporterId);
}
