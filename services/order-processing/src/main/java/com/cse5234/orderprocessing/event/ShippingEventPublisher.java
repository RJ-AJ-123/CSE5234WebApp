package com.cse5234.orderprocessing.event;

import com.cse5234.orderprocessing.dto.OrderRequest.ShippingRequest;
import com.cse5234.orderprocessing.repository.OrderRepository.OrderLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import software.amazon.awssdk.services.eventbridge.EventBridgeClient;
import software.amazon.awssdk.services.eventbridge.model.PutEventsRequestEntry;
import software.amazon.awssdk.services.eventbridge.model.PutEventsResponse;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Asynchronous integration with the shipping service (Lab 9): puts a "ShippingRequested" event
 * on EventBridge. A rule routes it (through the "shipping" SNS topic) to the shipping Lambda,
 * so order-processing never calls the shipping service directly.
 *
 * <p>Each order line becomes one packet whose weight is quantity x the per-item weight.
 *
 * <p>For local runs without AWS (docker compose), set {@code SHIPPING_HTTP_BASE_URL} to the
 * shipping service's base URL: the same detail is then POSTed to {@code {base}/shipping}
 * instead of going through EventBridge.
 */
@Component
public class ShippingEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ShippingEventPublisher.class);
    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final EventBridgeClient eventBridge;
    private final String eventBusName;
    private final String source;
    private final String detailType;
    private final String businessId;
    private final BigDecimal itemWeightLbs;
    private final RestClient httpClient;

    public ShippingEventPublisher(
            EventBridgeClient eventBridge,
            @Value("${shipping.event.bus-name}") String eventBusName,
            @Value("${shipping.event.source}") String source,
            @Value("${shipping.event.detail-type}") String detailType,
            @Value("${shipping.business-id}") String businessId,
            @Value("${shipping.item-weight-lbs}") BigDecimal itemWeightLbs,
            @Value("${shipping.http-base-url:}") String httpBaseUrl,
            RestClient.Builder restClientBuilder
    ) {
        this.eventBridge = eventBridge;
        this.eventBusName = eventBusName;
        this.source = source;
        this.detailType = detailType;
        this.businessId = businessId;
        this.itemWeightLbs = itemWeightLbs;
        this.httpClient = httpBaseUrl == null || httpBaseUrl.isBlank()
                ? null
                : restClientBuilder.baseUrl(httpBaseUrl).build();
    }

    /** Publishes the event. Throws if EventBridge rejects it; the caller decides how to react. */
    public void publish(String orderConfirmation, ShippingRequest shipping, List<OrderLine> lines) {
        if (httpClient != null) {
            String body = httpClient.post()
                    .uri("/shipping")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(buildDetail(orderConfirmation, shipping, lines))
                    .retrieve()
                    .body(String.class);
            log.info("Posted shipping request for order {} directly: {}", orderConfirmation, body);
            return;
        }
        String detail = JSON.writeValueAsString(buildDetail(orderConfirmation, shipping, lines));

        PutEventsResponse response = eventBridge.putEvents(request -> request.entries(
                PutEventsRequestEntry.builder()
                        .eventBusName(eventBusName)
                        .source(source)
                        .detailType(detailType)
                        .detail(detail)
                        .build()));

        if (response.failedEntryCount() != null && response.failedEntryCount() > 0) {
            var entry = response.entries().get(0);
            throw new IllegalStateException("EventBridge rejected the shipping event: "
                    + entry.errorCode() + " " + entry.errorMessage());
        }
        log.info("Published {} for order {} (event {})", detailType, orderConfirmation,
                response.entries().get(0).eventId());
    }

    /** The shared contract with the shipping service's ShippingRequest. */
    Map<String, Object> buildDetail(String orderConfirmation, ShippingRequest shipping, List<OrderLine> lines) {
        Map<String, Object> address = new LinkedHashMap<>();
        address.put("name", shipping.name());
        address.put("addressLine1", shipping.addressLine1());
        address.put("addressLine2", shipping.addressLine2());
        address.put("city", shipping.city());
        address.put("state", shipping.state());
        address.put("zip", shipping.zip());

        List<BigDecimal> packetWeights = lines.stream()
                .map(line -> itemWeightLbs.multiply(BigDecimal.valueOf(line.quantity())))
                .toList();

        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("businessId", businessId);
        detail.put("orderConfirmation", orderConfirmation);
        detail.put("address", address);
        detail.put("numberOfPackets", packetWeights.size());
        detail.put("packetWeights", packetWeights);
        return detail;
    }
}
