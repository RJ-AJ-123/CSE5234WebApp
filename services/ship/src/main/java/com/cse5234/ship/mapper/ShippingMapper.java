package com.cse5234.ship.mapper;

import com.cse5234.ship.dto.ShippingRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/** SQL is defined in mapper/ShippingMapper.xml. */
@Mapper
public interface ShippingMapper {
    void insertShipment(@Param("token") String token,
                        @Param("request") ShippingRequest request,
                        @Param("key") GeneratedId key);

    void insertPacket(@Param("shipmentId") long shipmentId,
                      @Param("packetNumber") int packetNumber,
                      @Param("weight") BigDecimal weight);

    /** Token of a shipment already started for this order, or null. */
    String findToken(@Param("businessId") String businessId,
                     @Param("orderConfirmation") String orderConfirmation);

    /** Mutable holder for MyBatis to write the database-generated primary key. */
    class GeneratedId {
        private long id;

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }
    }
}
