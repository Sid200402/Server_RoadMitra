package com.logistics.fleet.service.impl;

import com.logistics.fleet.dto.RegisterDriverRequest;
import com.logistics.fleet.dto.RegisterVehicleRequest;
import com.logistics.fleet.enums.TripStatus;
import com.logistics.fleet.service.FleetService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FleetServiceImpl implements FleetService {

    private final EntityManager entityManager;

    @Override
    @Transactional
    public UUID registerVehicle(UUID transporterId, RegisterVehicleRequest req) {
        UUID id = UUID.randomUUID();
        entityManager.createNativeQuery("""
                INSERT INTO vehicles (id, transporter_id, registration_number, vehicle_type, payload_capacity_tons, number_of_tyres, vehicle_model, fuel_type)
                VALUES (:id, :tid, :reg, :vType, :cap, :tyres, :model, :fuel)
                """)
                .setParameter("id", id)
                .setParameter("tid", transporterId)
                .setParameter("reg", req.registrationNumber())
                .setParameter("vType", req.vehicleType())
                .setParameter("cap", req.payloadCapacityTons())
                .setParameter("tyres", req.numberOfTyres())
                .setParameter("model", req.vehicleModel())
                .setParameter("fuel", req.fuelType())
                .executeUpdate();
        return id;
    }

    @Override
    @Transactional
    public UUID registerDriver(UUID transporterId, RegisterDriverRequest req) {
        UUID id = UUID.randomUUID();
        entityManager.createNativeQuery("""
                INSERT INTO drivers (id, transporter_id, full_name, mobile_number, driving_licence_number)
                VALUES (:id, :tid, :name, :mobile, :licence)
                """)
                .setParameter("id", id)
                .setParameter("tid", transporterId)
                .setParameter("name", req.fullName())
                .setParameter("mobile", req.mobileNumber())
                .setParameter("licence", req.drivingLicenceNumber())
                .executeUpdate();
        return id;
    }

    @Override
    @Transactional
    public void updateTripStatus(UUID actorId, UUID tripId, TripStatus status, String actorRole, Double lat, Double lng) {
        entityManager.createNativeQuery("UPDATE trips SET status = :status, updated_at = NOW() WHERE id = :id")
                .setParameter("status", status.name())
                .setParameter("id", tripId)
                .executeUpdate();

        entityManager.createNativeQuery("""
                INSERT INTO trip_events (id, trip_id, status, performed_by, performed_by_role, lat, lng)
                VALUES (:id, :tripId, :status, :actorId, :role, :lat, :lng)
                """)
                .setParameter("id", UUID.randomUUID())
                .setParameter("tripId", tripId)
                .setParameter("status", status.name())
                .setParameter("actorId", actorId)
                .setParameter("role", actorRole)
                .setParameter("lat", lat)
                .setParameter("lng", lng)
                .executeUpdate();
    }
}
