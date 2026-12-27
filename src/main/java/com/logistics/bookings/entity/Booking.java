package com.logistics.bookings.entity;

import com.logistics.bookings.enums.BookingStatus;
import com.logistics.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "bookings")
@Getter
@Setter
public class Booking extends BaseEntity {

    @Column(name = "booking_code", nullable = false, unique = true, length = 40)
    private String bookingCode;

    @Column(name = "load_id", nullable = false, unique = true)
    private UUID loadId;

    @Column(name = "shipper_id", nullable = false)
    private UUID shipperId;

    @Column(name = "transporter_id", nullable = false)
    private UUID transporterId;

    @Column(name = "negotiation_id", nullable = false)
    private UUID negotiationId;

    @Column(name = "agreed_freight", nullable = false, precision = 12, scale = 2)
    private BigDecimal agreedFreight;

    @Column(name = "vehicle_id")
    private UUID vehicleId;

    @Column(name = "driver_id")
    private UUID driverId;

    @Column(name = "pickup_date", nullable = false)
    private LocalDate pickupDate;

    @Column(name = "payment_terms")
    private String paymentTerms;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BookingStatus status = BookingStatus.BOOKED;
}
