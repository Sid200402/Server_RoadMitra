package com.logistics.negotiations.service;

import com.logistics.negotiations.dto.SubmitProposalRequest;
import com.logistics.negotiations.entity.Negotiation;
import com.logistics.negotiations.entity.NegotiationProposal;

import java.util.List;
import java.util.UUID;

public interface NegotiationService {
    Negotiation contactShipper(UUID transporterId, UUID loadId);
    NegotiationProposal submitProposal(UUID userId, UUID negotiationId, SubmitProposalRequest request);
    Negotiation acceptProposal(UUID userId, UUID proposalId);
    void rejectProposal(UUID proposalId);
    List<Negotiation> getMyNegotiations(UUID userId);
}
