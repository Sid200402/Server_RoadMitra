package com.logistics.loads.service;

import com.logistics.loads.dto.CreateLoadRequest;
import com.logistics.loads.entity.Load;
import com.logistics.loads.repository.projection.NearbyLoadProjection;

import java.util.List;
import java.util.UUID;

public interface LoadService {
    UUID publishLoad(UUID shipperId, CreateLoadRequest request);
    List<NearbyLoadProjection> searchNearbyLoads(double lat, double lng, double radiusKm, String vehicleType, String dropState, int limit, int offset);
    List<Load> getShipperLoads(UUID shipperId);
    Load getLoadById(UUID loadId);
}
