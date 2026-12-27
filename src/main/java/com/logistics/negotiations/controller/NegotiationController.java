package com.logistics.negotiations.controller;

import com.logistics.common.dto.ApiResponse;
import com.logistics.negotiations.dto.SubmitProposalRequest;
import com.logistics.negotiations.entity.Negotiation;
import com.logistics.negotiations.entity.NegotiationProposal;
import com.logistics.negotiations.service.NegotiationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class NegotiationController {

    private final NegotiationService negotiationService;

    @PostMapping("/loads/{loadId}/contact")
    public ApiResponse<Negotiation> contactShipper(
            @AuthenticationPrincipal UUID transporterId,
            @PathVariable UUID loadId
    ) {
        return ApiResponse.ok("Contact recorded", negotiationService.contactShipper(transporterId, loadId));
    }

    @PostMapping("/negotiations/{negotiationId}/proposals")
    public ApiResponse<NegotiationProposal> submitProposal(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID negotiationId,
            @Valid @RequestBody SubmitProposalRequest req
    ) {
        return ApiResponse.ok("Proposal submitted", negotiationService.submitProposal(userId, negotiationId, req));
    }

    @PostMapping("/proposals/{proposalId}/accept")
    public ApiResponse<Negotiation> acceptProposal(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID proposalId
    ) {
        return ApiResponse.ok("Confirmation recorded", negotiationService.acceptProposal(userId, proposalId));
    }

    @PostMapping("/proposals/{proposalId}/reject")
    public ApiResponse<Map<String, Object>> rejectProposal(@PathVariable UUID proposalId) {
        negotiationService.rejectProposal(proposalId);
        return ApiResponse.ok("Proposal rejected", Map.of("proposalId", proposalId));
    }

    @GetMapping("/negotiations")
    public ApiResponse<List<Negotiation>> myNegotiations(@AuthenticationPrincipal UUID userId) {
        return ApiResponse.ok(negotiationService.getMyNegotiations(userId));
    }
}
