package com.logistics.loads.repository.projection;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface NearbyLoadProjection {
    UUID getId();
    String getLoadCode();
    String getPickupCity();
    String getDropCity();
    LocalDate getPickupDate();
    String getGoodsCategory();
    BigDecimal getGoodsWeight();
    String getWeightUnit();
    String getVehicleType();
    BigDecimal getExpectedFreight();
    Double getDistanceKm();
}
