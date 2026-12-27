package com.logistics.negotiations.repository;

import com.logistics.negotiations.entity.NegotiationProposal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NegotiationProposalRepository extends JpaRepository<NegotiationProposal, UUID> {
    List<NegotiationProposal> findByNegotiationIdOrderByCreatedAtDesc(UUID negotiationId);
}
