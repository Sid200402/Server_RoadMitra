package com.logistics.loads.repository;

import com.logistics.loads.entity.Load;
import com.logistics.loads.repository.projection.NearbyLoadProjection;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadRepository extends JpaRepository<Load, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM Load l WHERE l.id = :id")
    Optional<Load> findByIdForUpdate(@Param("id") UUID id);

    List<Load> findByShipperIdOrderByCreatedAtDesc(UUID shipperId);

    @Query(value = """
            SELECT l.id,
                   l.load_code AS loadCode,
                   l.pickup_city AS pickupCity,
                   l.drop_city AS dropCity,
                   l.pickup_date AS pickupDate,
                   l.goods_category AS goodsCategory,
                   l.goods_weight AS goodsWeight,
                   l.weight_unit AS weightUnit,
                   l.vehicle_type AS vehicleType,
                   l.expected_freight AS expectedFreight,
                   ROUND((ST_Distance(l.pickup_point, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography) / 1000.0)::numeric, 2) AS distanceKm
            FROM loads l
            WHERE l.status = 'OPEN'
              AND l.pickup_date >= CURRENT_DATE
              AND ST_DWithin(
                    l.pickup_point,
                    ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography,
                    :radiusKm * 1000.0
                  )
              AND (:vehicleType IS NULL OR l.vehicle_type = :vehicleType)
              AND (:dropState IS NULL OR l.drop_state = :dropState)
            ORDER BY distanceKm ASC, l.created_at DESC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<NearbyLoadProjection> findNearbyOpenLoads(
            @Param("lat") double lat,
            @Param("lng") double lng,
            @Param("radiusKm") double radiusKm,
            @Param("vehicleType") String vehicleType,
            @Param("dropState") String dropState,
            @Param("limit") int limit,
            @Param("offset") int offset
    );
}
