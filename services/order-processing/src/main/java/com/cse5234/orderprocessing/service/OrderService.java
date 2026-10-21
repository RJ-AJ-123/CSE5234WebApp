package com.cse5234.orderprocessing.service;

import com.cse5234.orderprocessing.client.InventoryClient;
import com.cse5234.orderprocessing.dto.OrderRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {

    private final InventoryClient inventoryClient;

    public OrderService(InventoryClient inventoryClient) {
        this.inventoryClient = inventoryClient;
    }

    public ResponseEntity<Map<String, Object>> processOrder(OrderRequest order) {
        validateOrder(order);

        for (var item : order.items()) {
            int availableQuantity;
            try {
                availableQuantity = inventoryClient.getAvailableQuantity(item.productId());
            } catch (RestClientException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to check inventory.");
            }
            if (item.quantity() > availableQuantity) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                        "productId", item.productId(),
                        "availableQuantity", availableQuantity
                ));
            }
        }

        String confirmationNumber = "CONF-" + UUID.randomUUID();
        // TODO: Save the order to the database with its confirmation number, shipping details,
        // item snapshots (name, verified unit price, quantity), and server-calculated total.
        return ResponseEntity.ok(Map.of("confirmationNumber", confirmationNumber));
    }

    /** Validate the whole request before making any inventory calls. */
    private void validateOrder(OrderRequest order) {
        if (order == null || order.items() == null || order.items().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An order must contain at least one item.");
        }

        var payment = order.payment();
        if (payment == null || hasBlank(payment.cardNumber(), payment.expirationDate(),
                payment.cvvCode(), payment.cardHolderName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All payment fields are required.");
        }

        var shipping = order.shipping();
        if (shipping == null || hasBlank(shipping.name(), shipping.addressLine1(),
                shipping.city(), shipping.state(), shipping.zip())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All shipping fields except addressLine2 are required.");
        }

        for (var item : order.items()) {
            if (item == null || hasBlank(item.productId())
                    || item.quantity() == null || item.quantity() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each item needs a product ID and a positive quantity.");
            }
        }
    }

    private boolean hasBlank(String... values) {
        for (String value : values) {
            if (value == null || value.isBlank()) {
                return true;
            }
        }
        return false;
    }
}
