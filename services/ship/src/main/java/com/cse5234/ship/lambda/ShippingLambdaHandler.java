package com.cse5234.ship.lambda;

import com.amazonaws.serverless.proxy.spring.SpringDelegatingLambdaContainerHandler;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestStreamHandler;
import com.cse5234.ship.ShipApplication;
import com.cse5234.ship.dto.ShippingRequest;
import com.cse5234.ship.service.ShippingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Lambda entry point for the shipping function. One function serves both triggers:
 * <ul>
 *   <li>SNS (EventBridge rule -> SNS topic "shipping" -> this Lambda): each
 *       {@code Records[].Sns.Message} is an EventBridge event whose {@code detail} is a
 *       {@link ShippingRequest}.</li>
 *   <li>EventBridge invoking the Lambda directly: the input is the EventBridge event.</li>
 *   <li>Anything else (API Gateway POST /shipping) is passed to the Spring Boot web adapter.</li>
 * </ul>
 * Set the function's Handler to {@code com.cse5234.ship.lambda.ShippingLambdaHandler}.
 */
public class ShippingLambdaHandler implements RequestStreamHandler {

    private static final Logger log = LoggerFactory.getLogger(ShippingLambdaHandler.class);
    private static final JsonMapper JSON = JsonMapper.builder().build();

    private static ConfigurableApplicationContext eventContext;
    private static SpringDelegatingLambdaContainerHandler httpHandler;

    @Override
    public void handleRequest(InputStream input, OutputStream output, Context context) throws IOException {
        byte[] body = input.readAllBytes();
        JsonNode event = JSON.readTree(body);

        List<JsonNode> eventBridgeEvents = extractEventBridgeEvents(event);
        if (eventBridgeEvents == null) {
            httpHandler().handleRequest(new ByteArrayInputStream(body), output, context);
            return;
        }

        ShippingService service = eventContext().getBean(ShippingService.class);
        List<String> tokens = new ArrayList<>();
        for (JsonNode eventBridgeEvent : eventBridgeEvents) {
            ShippingRequest request = toShippingRequest(eventBridgeEvent);
            String token = service.startShipment(request);
            log.info("Started shipment {} for order {}", token, request.orderConfirmation());
            tokens.add(token);
        }
        output.write(JSON.writeValueAsBytes(java.util.Map.of("shippingTokens", tokens)));
    }

    /** Returns the EventBridge events in an SNS or EventBridge invocation, or null for HTTP. */
    static List<JsonNode> extractEventBridgeEvents(JsonNode event) {
        if (event.has("detail-type") && event.has("detail")) {
            return List.of(event);
        }
        JsonNode records = event.get("Records");
        if (records == null || !records.isArray()) {
            return null;
        }
        List<JsonNode> events = new ArrayList<>();
        for (JsonNode record : records) {
            JsonNode sns = record.get("Sns");
            if (sns == null || sns.get("Message") == null) {
                throw new IllegalArgumentException("Unsupported record: only SNS records are handled.");
            }
            events.add(JSON.readTree(sns.get("Message").asString()));
        }
        return events;
    }

    /** The detail may arrive as a JSON object or, if a publisher double-encoded it, as a string. */
    static ShippingRequest toShippingRequest(JsonNode eventBridgeEvent) {
        JsonNode detail = eventBridgeEvent.get("detail");
        if (detail == null || detail.isNull()) {
            throw new IllegalArgumentException("EventBridge event has no detail.");
        }
        if (detail.isString()) {
            detail = JSON.readTree(detail.asString());
        }
        return JSON.treeToValue(detail, ShippingRequest.class);
    }

    private static synchronized ConfigurableApplicationContext eventContext() {
        if (eventContext == null) {
            eventContext = new SpringApplicationBuilder(ShipApplication.class)
                    .web(WebApplicationType.NONE)
                    .run();
        }
        return eventContext;
    }

    private static synchronized SpringDelegatingLambdaContainerHandler httpHandler() {
        if (httpHandler == null) {
            try {
                httpHandler = new SpringDelegatingLambdaContainerHandler(ShipApplication.class);
            } catch (Exception exception) {
                throw new IllegalStateException("Unable to start the web adapter.", exception);
            }
        }
        return httpHandler;
    }
}
