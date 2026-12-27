package com.logistics.bookings.service.impl;

import com.logistics.bookings.entity.Booking;
import com.logistics.bookings.enums.BookingStatus;
import com.logistics.bookings.repository.BookingRepository;
import com.logistics.bookings.service.BookingService;
import com.logistics.loads.entity.Load;
import com.logistics.loads.enums.LoadStatus;
import com.logistics.loads.repository.LoadRepository;
import com.logistics.negotiations.entity.Negotiation;
import com.logistics.negotiations.entity.NegotiationProposal;
import com.logistics.negotiations.enums.NegotiationStatus;
import com.logistics.negotiations.repository.NegotiationProposalRepository;
import com.logistics.negotiations.repository.NegotiationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final LoadRepository loadRepository;
    private final NegotiationRepository negotiationRepository;
    private final NegotiationProposalRepository proposalRepository;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public Booking confirmBooking(UUID negotiationId, UUID actingUserId) {
        Negotiation negotiation = negotiationRepository.findById(negotiationId)
                .orElseThrow(() -> new IllegalArgumentException("Negotiation not found"));

        if (!negotiation.isShipperConfirmed() || !negotiation.isTransporterConfirmed()) {
            throw new IllegalStateException("Both shipper and transporter must confirm the final proposal before booking");
        }

        Load load = loadRepository.findByIdForUpdate(negotiation.getLoadId())
                .orElseThrow(() -> new IllegalArgumentException("Load not found"));

        if (load.getStatus() != LoadStatus.OPEN) {
            throw new IllegalStateException("Load is no longer available for booking");
        }

        NegotiationProposal proposal = proposalRepository.findById(negotiation.getActiveProposalId())
                .orElseThrow(() -> new IllegalStateException("Active proposal not found"));

        load.setStatus(LoadStatus.BOOKED);
        loadRepository.save(load);

        negotiation.setStatus(NegotiationStatus.BOOKED);
        negotiationRepository.save(negotiation);

        List<Negotiation> competing = negotiationRepository.findByLoadIdAndIdNot(load.getId(), negotiation.getId());
        for (Negotiation other : competing) {
            if (other.getStatus() != NegotiationStatus.REJECTED && other.getStatus() != NegotiationStatus.WITHDRAWN) {
                other.setStatus(NegotiationStatus.EXPIRED);
            }
        }
        negotiationRepository.saveAll(competing);

        Booking booking = new Booking();
        booking.setBookingCode("BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        booking.setLoadId(load.getId());
        booking.setShipperId(load.getShipperId());
        booking.setTransporterId(negotiation.getTransporterId());
        booking.setNegotiationId(negotiation.getId());
        booking.setAgreedFreight(proposal.getFreightAmount());
        booking.setPickupDate(proposal.getPickupDate());
        booking.setPaymentTerms(proposal.getPaymentTerms());
        booking.setStatus(BookingStatus.BOOKED);

        return bookingRepository.save(booking);
    }

    @Override
    public List<Booking> getMyBookings(UUID userId) {
        return bookingRepository.findByShipperIdOrTransporterIdOrderByCreatedAtDesc(userId, userId);
    }
}
