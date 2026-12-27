package com.logistics.bookings.service;

import com.logistics.bookings.entity.Booking;

import java.util.List;
import java.util.UUID;

public interface BookingService {
    Booking confirmBooking(UUID negotiationId, UUID actingUserId);
    List<Booking> getMyBookings(UUID userId);
}
