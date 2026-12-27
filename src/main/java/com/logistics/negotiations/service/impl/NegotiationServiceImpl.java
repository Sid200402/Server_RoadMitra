package com.logistics.negotiations.service.impl;

import com.logistics.loads.entity.Load;
import com.logistics.loads.enums.LoadStatus;
import com.logistics.loads.repository.LoadRepository;
import com.logistics.negotiations.dto.SubmitProposalRequest;
import com.logistics.negotiations.entity.Negotiation;
import com.logistics.negotiations.entity.NegotiationProposal;
import com.logistics.negotiations.enums.NegotiationStatus;
import com.logistics.negotiations.enums.ProposalStatus;
import com.logistics.negotiations.enums.ProposalType;
import com.logistics.negotiations.repository.NegotiationProposalRepository;
import com.logistics.negotiations.repository.NegotiationRepository;
import com.logistics.negotiations.service.NegotiationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NegotiationServiceImpl implements NegotiationService {

    private final LoadRepository loadRepository;
    private final NegotiationRepository negotiationRepository;
    private final NegotiationProposalRepository proposalRepository;

    @Override
    @Transactional
    public Negotiation contactShipper(UUID transporterId, UUID loadId) {
        Load load = loadRepository.findById(loadId)
                .orElseThrow(() -> new IllegalArgumentException("Load not found"));

        if (load.getStatus() != LoadStatus.OPEN) {
            throw new IllegalStateException("Load is not OPEN");
        }

        return negotiationRepository.findByLoadIdAndTransporterId(loadId, transporterId)
                .orElseGet(() -> {
                    Negotiation n = new Negotiation();
                    n.setLoadId(loadId);
                    n.setShipperId(load.getShipperId());
                    n.setTransporterId(transporterId);
                    n.setStatus(NegotiationStatus.CONTACTED);
                    return negotiationRepository.save(n);
                });
    }

    @Override
    @Transactional
    public NegotiationProposal submitProposal(UUID userId, UUID negotiationId, SubmitProposalRequest req) {
        Negotiation negotiation = negotiationRepository.findById(negotiationId)
                .orElseThrow(() -> new IllegalArgumentException("Negotiation not found"));

        NegotiationProposal proposal = new NegotiationProposal();
        proposal.setNegotiationId(negotiationId);
        proposal.setProposedBy(userId);
        proposal.setProposalType(req.counterProposal() ? ProposalType.COUNTER_PROPOSAL : ProposalType.PROPOSAL);
        proposal.setFreightAmount(req.freightAmount());
        proposal.setProposedVehicle(req.proposedVehicle());
        proposal.setPickupDate(req.pickupDate());
        proposal.setPaymentTerms(req.paymentTerms());
        proposal.setRemarks(req.remarks());
        proposal = proposalRepository.save(proposal);

        negotiation.setActiveProposalId(proposal.getId());
        negotiation.setStatus(req.counterProposal() ? NegotiationStatus.COUNTER_PROPOSED : NegotiationStatus.PROPOSAL_SENT);
        negotiation.setShipperConfirmed(false);
        negotiation.setTransporterConfirmed(false);
        negotiationRepository.save(negotiation);

        return proposal;
    }

    @Override
    @Transactional
    public Negotiation acceptProposal(UUID userId, UUID proposalId) {
        NegotiationProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));
        Negotiation negotiation = negotiationRepository.findById(proposal.getNegotiationId())
                .orElseThrow(() -> new IllegalArgumentException("Negotiation not found"));

        if (userId.equals(negotiation.getShipperId())) {
            negotiation.setShipperConfirmed(true);
        } else if (userId.equals(negotiation.getTransporterId())) {
            negotiation.setTransporterConfirmed(true);
        } else {
            throw new IllegalArgumentException("Not a participant in this negotiation");
        }

        if (negotiation.isShipperConfirmed() && negotiation.isTransporterConfirmed()) {
            proposal.setStatus(ProposalStatus.ACCEPTED);
            proposalRepository.save(proposal);
            negotiation.setStatus(NegotiationStatus.ACCEPTED);
        } else {
            negotiation.setStatus(NegotiationStatus.NEGOTIATING);
        }

        return negotiationRepository.save(negotiation);
    }

    @Override
    @Transactional
    public void rejectProposal(UUID proposalId) {
        NegotiationProposal proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new IllegalArgumentException("Proposal not found"));
        proposal.setStatus(ProposalStatus.REJECTED);
        proposalRepository.save(proposal);

        Negotiation negotiation = negotiationRepository.findById(proposal.getNegotiationId())
                .orElseThrow(() -> new IllegalArgumentException("Negotiation not found"));
        negotiation.setStatus(NegotiationStatus.REJECTED);
        negotiationRepository.save(negotiation);
    }

    @Override
    public List<Negotiation> getMyNegotiations(UUID userId) {
        return negotiationRepository.findByShipperIdOrTransporterIdOrderByUpdatedAtDesc(userId, userId);
    }
}
