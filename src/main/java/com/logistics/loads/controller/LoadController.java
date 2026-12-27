package com.logistics.loads.controller;

import com.logistics.common.dto.ApiResponse;
import com.logistics.loads.dto.CreateLoadRequest;
import com.logistics.loads.entity.Load;
import com.logistics.loads.repository.projection.NearbyLoadProjection;
import com.logistics.loads.service.LoadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loads")
@RequiredArgsConstructor
public class LoadController {

    private final LoadService loadService;

    @PostMapping
    public ApiResponse<UUID> publishLoad(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody CreateLoadRequest req
    ) {
        return ApiResponse.ok("Load published", loadService.publishLoad(userId, req));
    }

    @GetMapping
    public ApiResponse<List<NearbyLoadProjection>> searchNearbyLoads(
            @RequestParam(defaultValue = "22.5726") double lat,
            @RequestParam(defaultValue = "88.3639") double lng,
            @RequestParam(defaultValue = "50") double radiusKm,
            @RequestParam(required = false) String vehicleType,
            @RequestParam(required = false) String dropState,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "0") int offset
    ) {
        return ApiResponse.ok(loadService.searchNearbyLoads(lat, lng, radiusKm, vehicleType, dropState, limit, offset));
    }

    @GetMapping("/my")
    public ApiResponse<List<Load>> myLoads(@AuthenticationPrincipal UUID userId) {
        return ApiResponse.ok(loadService.getShipperLoads(userId));
    }

    @GetMapping("/{id}")
    public ApiResponse<Load> getLoad(@PathVariable UUID id) {
        return ApiResponse.ok(loadService.getLoadById(id));
    }
}
