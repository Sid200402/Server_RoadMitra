package com.logistics.loads.entity;

import com.logistics.common.entity.BaseEntity;
import com.logistics.loads.enums.LoadStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "loads")
@Getter
@Setter
public class Load extends BaseEntity {

    @Column(name = "load_code", nullable = false, unique = true, length = 40)
    private String loadCode;

    @Column(name = "shipper_id", nullable = false)
    private UUID shipperId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private LoadStatus status = LoadStatus.OPEN;

    @Column(name = "pickup_state", nullable = false)
    private String pickupState;
    @Column(name = "pickup_district", nullable = false)
    private String pickupDistrict;
    @Column(name = "pickup_city", nullable = false)
    private String pickupCity;
    @Column(name = "pickup_locality")
    private String pickupLocality;
    @Column(name = "pickup_address", nullable = false)
    private String pickupAddress;
    @Column(name = "pickup_lat", nullable = false)
    private double pickupLat;
    @Column(name = "pickup_lng", nullable = false)
    private double pickupLng;

    @Column(name = "drop_state", nullable = false)
    private String dropState;
    @Column(name = "drop_district", nullable = false)
    private String dropDistrict;
    @Column(name = "drop_city", nullable = false)
    private String dropCity;
    @Column(name = "drop_locality")
    private String dropLocality;
    @Column(name = "drop_address", nullable = false)
    private String dropAddress;
    @Column(name = "drop_lat", nullable = false)
    private double dropLat;
    @Column(name = "drop_lng", nullable = false)
    private double dropLng;

    @Column(name = "goods_category", nullable = false)
    private String goodsCategory;
    @Column(name = "goods_description", nullable = false)
    private String goodsDescription;
    @Column(name = "goods_weight", nullable = false, precision = 12, scale = 2)
    private BigDecimal goodsWeight;
    @Column(name = "weight_unit", nullable = false)
    private String weightUnit;
    @Column(name = "vehicle_type", nullable = false)
    private String vehicleType;
    @Column(name = "number_of_vehicles", nullable = false)
    private int numberOfVehicles = 1;
    @Column(name = "pickup_date", nullable = false)
    private LocalDate pickupDate;
    @Column(name = "expected_freight", precision = 12, scale = 2)
    private BigDecimal expectedFreight;
    @Column(name = "loading_type")
    private String loadingType;
    @Column(name = "unloading_type")
    private String unloadingType;
    @Column(name = "special_instructions")
    private String specialInstructions;
}
