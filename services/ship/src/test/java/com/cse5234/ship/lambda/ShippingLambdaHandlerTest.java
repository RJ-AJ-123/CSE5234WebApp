package com.cse5234.ship.lambda;

import com.cse5234.ship.dto.ShippingRequest;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShippingLambdaHandlerTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private static final String DETAIL = """
            {"businessId":"CSE5234-STORE-001","orderConfirmation":"CONF-000042",
             "address":{"name":"Ada","addressLine1":"1 Main St","city":"Columbus","state":"OH","zip":"43210"},
             "numberOfPackets":2,"packetWeights":[2.0,1.0]}""";

    private static final String EVENT = """
            {"detail-type":"ShippingRequested","source":"cse5234.order","detail":%s}""".formatted(DETAIL);

    @Test
    void directEventBridgeInvocationIsOneEvent() {
        List<JsonNode> events = ShippingLambdaHandler.extractEventBridgeEvents(JSON.readTree(EVENT));

        assertThat(events).hasSize(1);
        assertThat(ShippingLambdaHandler.toShippingRequest(events.get(0)).orderConfirmation()).isEqualTo("CONF-000042");
    }

    @Test
    void snsRecordsAreUnwrapped() {
        String sns = JSON.writeValueAsString(java.util.Map.of("Records", List.of(
                java.util.Map.of("Sns", java.util.Map.of("Message", EVENT)),
                java.util.Map.of("Sns", java.util.Map.of("Message", EVENT)))));

        assertThat(ShippingLambdaHandler.extractEventBridgeEvents(JSON.readTree(sns))).hasSize(2);
    }

    @Test
    void apiGatewayRequestsAreLeftToTheWebAdapter() {
        String http = """
                {"httpMethod":"POST","path":"/shipping","body":"{}"}""";

        assertThat(ShippingLambdaHandler.extractEventBridgeEvents(JSON.readTree(http))).isNull();
    }

    @Test
    void doubleEncodedDetailIsParsed() {
        String event = JSON.writeValueAsString(java.util.Map.of("detail-type", "ShippingRequested", "detail", DETAIL));

        ShippingRequest request = ShippingLambdaHandler.toShippingRequest(JSON.readTree(event));

        assertThat(request.numberOfPackets()).isEqualTo(2);
        assertThat(request.packetWeights()).containsExactly(new BigDecimal("2.0"), new BigDecimal("1.0"));
        assertThat(request.address().city()).isEqualTo("Columbus");
    }

    @Test
    void nonSnsRecordsAreRejected() {
        String s3 = """
                {"Records":[{"s3":{}}]}""";

        assertThatThrownBy(() -> ShippingLambdaHandler.extractEventBridgeEvents(JSON.readTree(s3)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
