package com.cse5234.ship.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;

/**
 * A shipment request. The same JSON is accepted by POST /shipping and as the {@code detail}
 * of the EventBridge "ShippingRequested" event published by order-processing.
 *
 * <pre>
 * {
 *   "businessId": "CSE5234-STORE-001",
 *   "orderConfirmation": "CONF-000042",
 *   "address": {"name": "...", "addressLine1": "...", "addressLine2": null,
 *               "city": "...", "state": "OH", "zip": "43210"},
 *   "numberOfPackets": 2,
 *   "packetWeights": [10.0, 3.0]
 * }
 * </pre>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ShippingRequest(
        String businessId,
        String orderConfirmation,
        Address address,
        Integer numberOfPackets,
        List<BigDecimal> packetWeights
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Address(
            String name,
            String addressLine1,
            String addressLine2,
            String city,
            String state,
            String zip
    ) {
    }
}
