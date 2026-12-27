package com.logistics.bookings.controller;

import com.logistics.bookings.dto.ConfirmBookingRequest;
import com.logistics.bookings.entity.Booking;
import com.logistics.bookings.service.BookingService;
import com.logistics.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ApiResponse<Booking> confirmBooking(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody ConfirmBookingRequest req
    ) {
        return ApiResponse.ok("Booking confirmed", bookingService.confirmBooking(req.negotiationId(), userId));
    }

    @GetMapping
    public ApiResponse<List<Booking>> listMyBookings(@AuthenticationPrincipal UUID userId) {
        return ApiResponse.ok(bookingService.getMyBookings(userId));
    }
}
