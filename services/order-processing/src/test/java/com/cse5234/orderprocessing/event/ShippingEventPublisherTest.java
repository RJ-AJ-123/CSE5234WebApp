package com.cse5234.orderprocessing.event;

import com.cse5234.orderprocessing.dto.OrderRequest.ShippingRequest;
import com.cse5234.orderprocessing.repository.OrderRepository.OrderLine;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ShippingEventPublisherTest {

    private final ShippingEventPublisher publisher = new ShippingEventPublisher(null, "default",
            "cse5234.order", "ShippingRequested", "CSE5234-STORE-001", new BigDecimal("1.5"), "", RestClient.builder());

    @Test
    @SuppressWarnings("unchecked")
    void detailHasOnePacketPerLineWeighingQuantityTimesItemWeight() {
        ShippingRequest address = new ShippingRequest("Ada", "1 Main St", "Apt 2", "Columbus", "OH", "43210", "ada@example.com");

        Map<String, Object> detail = publisher.buildDetail("CONF-000042", address, List.of(
                OrderLine.priced("tessera-01", "Jacket", 2, new BigDecimal("68.00")),
                OrderLine.priced("tessera-07", "Locket", 1, new BigDecimal("24.50"))));

        assertThat(detail).containsEntry("businessId", "CSE5234-STORE-001")
                .containsEntry("orderConfirmation", "CONF-000042")
                .containsEntry("numberOfPackets", 2);
        assertThat((List<BigDecimal>) detail.get("packetWeights"))
                .containsExactly(new BigDecimal("3.0"), new BigDecimal("1.5"));
        assertThat((Map<String, Object>) detail.get("address"))
                .containsEntry("addressLine2", "Apt 2").containsEntry("zip", "43210");
    }
}
