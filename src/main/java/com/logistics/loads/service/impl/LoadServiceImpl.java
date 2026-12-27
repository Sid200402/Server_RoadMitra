package com.logistics.loads.service.impl;

import com.logistics.loads.dto.CreateLoadRequest;
import com.logistics.loads.entity.Load;
import com.logistics.loads.repository.LoadRepository;
import com.logistics.loads.repository.projection.NearbyLoadProjection;
import com.logistics.loads.service.LoadService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoadServiceImpl implements LoadService {

    private final LoadRepository loadRepository;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public UUID publishLoad(UUID shipperId, CreateLoadRequest req) {
        UUID id = UUID.randomUUID();
        String loadCode = "LD-" + id.toString().substring(0, 8).toUpperCase();

        entityManager.createNativeQuery("""
                INSERT INTO loads (
                    id, load_code, shipper_id, status,
                    pickup_state, pickup_district, pickup_city, pickup_locality, pickup_address, pickup_lat, pickup_lng, pickup_point,
                    drop_state, drop_district, drop_city, drop_locality, drop_address, drop_lat, drop_lng, drop_point,
                    goods_category, goods_description, goods_weight, weight_unit, vehicle_type, number_of_vehicles,
                    pickup_date, expected_freight, loading_type, unloading_type, special_instructions
                ) VALUES (
                    :id, :loadCode, :shipperId, 'OPEN',
                    :pState, :pDist, :pCity, :pLoc, :pAddr, :pLat, :pLng, ST_SetSRID(ST_MakePoint(:pLng, :pLat), 4326)::geography,
                    :dState, :dDist, :dCity, :dLoc, :dAddr, :dLat, :dLng, ST_SetSRID(ST_MakePoint(:dLng, :dLat), 4326)::geography,
                    :gCat, :gDesc, :gWeight, :wUnit, :vType, :vCount,
                    :pDate, :expFreight, :lType, :uType, :instr
                )
                """)
                .setParameter("id", id)
                .setParameter("loadCode", loadCode)
                .setParameter("shipperId", shipperId)
                .setParameter("pState", req.pickupState())
                .setParameter("pDist", req.pickupDistrict())
                .setParameter("pCity", req.pickupCity())
                .setParameter("pLoc", req.pickupLocality())
                .setParameter("pAddr", req.pickupAddress())
                .setParameter("pLat", req.pickupLat())
                .setParameter("pLng", req.pickupLng())
                .setParameter("dState", req.dropState())
                .setParameter("dDist", req.dropDistrict())
                .setParameter("dCity", req.dropCity())
                .setParameter("dLoc", req.dropLocality())
                .setParameter("dAddr", req.dropAddress())
                .setParameter("dLat", req.dropLat())
                .setParameter("dLng", req.dropLng())
                .setParameter("gCat", req.goodsCategory())
                .setParameter("gDesc", req.goodsDescription())
                .setParameter("gWeight", req.goodsWeight())
                .setParameter("wUnit", req.weightUnit())
                .setParameter("vType", req.vehicleType())
                .setParameter("vCount", Math.max(1, req.numberOfVehicles()))
                .setParameter("pDate", req.pickupDate())
                .setParameter("expFreight", req.expectedFreight())
                .setParameter("lType", req.loadingType())
                .setParameter("uType", req.unloadingType())
                .setParameter("instr", req.specialInstructions())
                .executeUpdate();

        return id;
    }

    @Override
    public List<NearbyLoadProjection> searchNearbyLoads(double lat, double lng, double radiusKm, String vehicleType, String dropState, int limit, int offset) {
        return loadRepository.findNearbyOpenLoads(lat, lng, radiusKm, vehicleType, dropState, limit, offset);
    }

    @Override
    public List<Load> getShipperLoads(UUID shipperId) {
        return loadRepository.findByShipperIdOrderByCreatedAtDesc(shipperId);
    }

    @Override
    public Load getLoadById(UUID loadId) {
        return loadRepository.findById(loadId)
                .orElseThrow(() -> new IllegalArgumentException("Load not found"));
    }
}
