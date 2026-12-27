package com.logistics.fleet.service;

import com.logistics.fleet.dto.RegisterDriverRequest;
import com.logistics.fleet.dto.RegisterVehicleRequest;
import com.logistics.fleet.enums.TripStatus;

import java.util.UUID;

public interface FleetService {
    UUID registerVehicle(UUID transporterId, RegisterVehicleRequest request);
    UUID registerDriver(UUID transporterId, RegisterDriverRequest request);
    void updateTripStatus(UUID actorId, UUID tripId, TripStatus status, String actorRole, Double lat, Double lng);
}
