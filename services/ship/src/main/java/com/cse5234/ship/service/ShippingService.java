package com.cse5234.ship.service;

import com.cse5234.ship.dto.ShippingRequest;
import com.cse5234.ship.mapper.ShippingMapper;
import com.cse5234.ship.mapper.ShippingMapper.GeneratedId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;

/** Starts the shipping process: records the shipment and its packets and returns a token. */
@Service
public class ShippingService {

    private final ShippingMapper mapper;

    public ShippingService(ShippingMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Events can be delivered more than once (EventBridge and SNS are at-least-once), so a
     * second request for the same business ID and order reference returns the existing token
     * instead of creating a duplicate shipment.
     */
    @Transactional
    public String startShipment(ShippingRequest request) {
        validate(request);
        String existing = findExisting(request);
        if (existing != null) {
            return existing;
        }

        String token = "SHIP-" + UUID.randomUUID();
        GeneratedId shipmentId = new GeneratedId();
        try {
            mapper.insertShipment(token, request, shipmentId);
        } catch (DuplicateKeyException exception) {
            // A concurrent delivery of the same event saved it first.
            return findExisting(request);
        }
        for (int i = 0; i < request.packetWeights().size(); i++) {
            mapper.insertPacket(shipmentId.getId(), i + 1, request.packetWeights().get(i));
        }
        return token;
    }

    private String findExisting(ShippingRequest request) {
        if (request.orderConfirmation() == null || request.orderConfirmation().isBlank()) {
            return null;
        }
        return mapper.findToken(request.businessId(), request.orderConfirmation());
    }

    private void validate(ShippingRequest request) {
        if (request == null || isBlank(request.businessId())) {
            throw badRequest("businessId is required.");
        }
        var address = request.address();
        if (address == null || isBlank(address.name()) || isBlank(address.addressLine1())
                || isBlank(address.city()) || isBlank(address.state()) || isBlank(address.zip())) {
            throw badRequest("address needs name, addressLine1, city, state and zip.");
        }
        if (request.numberOfPackets() == null || request.numberOfPackets() <= 0) {
            throw badRequest("numberOfPackets must be positive.");
        }
        if (request.packetWeights() == null
                || request.packetWeights().size() != request.numberOfPackets()) {
            throw badRequest("packetWeights must list one weight per packet.");
        }
        for (BigDecimal weight : request.packetWeights()) {
            if (weight == null || weight.signum() <= 0) {
                throw badRequest("Each packet weight must be positive.");
            }
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
