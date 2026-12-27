package com.logistics.fleet.controller;

import com.logistics.common.dto.ApiResponse;
import com.logistics.fleet.dto.RegisterDriverRequest;
import com.logistics.fleet.dto.RegisterVehicleRequest;
import com.logistics.fleet.enums.TripStatus;
import com.logistics.fleet.service.FleetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class FleetController {

    private final FleetService fleetService;

    @PostMapping("/vehicles")
    public ApiResponse<UUID> registerVehicle(
            @AuthenticationPrincipal UUID transporterId,
            @Valid @RequestBody RegisterVehicleRequest req
    ) {
        return ApiResponse.ok("Vehicle registered", fleetService.registerVehicle(transporterId, req));
    }

    @PostMapping("/drivers")
    public ApiResponse<UUID> registerDriver(
            @AuthenticationPrincipal UUID transporterId,
            @Valid @RequestBody RegisterDriverRequest req
    ) {
        return ApiResponse.ok("Driver registered", fleetService.registerDriver(transporterId, req));
    }

    @PatchMapping("/trips/{tripId}/status")
    public ApiResponse<Map<String, Object>> updateTripStatus(
            @AuthenticationPrincipal UUID actorId,
            @PathVariable UUID tripId,
            @RequestParam TripStatus status,
            @RequestParam(defaultValue = "TRANSPORTER") String actorRole,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng
    ) {
        fleetService.updateTripStatus(actorId, tripId, status, actorRole, lat, lng);
        return ApiResponse.ok("Trip status updated", Map.of("tripId", tripId, "status", status));
    }
}
