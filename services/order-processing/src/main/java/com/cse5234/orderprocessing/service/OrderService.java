package com.cse5234.orderprocessing.service;

import com.cse5234.orderprocessing.client.InventoryClient;
import com.cse5234.orderprocessing.dto.OrderRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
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
        Map<String, Integer> quantities = mergeQuantities(order.items());

        for (Map.Entry<String, Integer> line : quantities.entrySet()) {
            int availableQuantity;
            try {
                availableQuantity = inventoryClient.getItem(line.getKey()).availableQuantity();
            } catch (RestClientException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to check inventory.");
            }
            if (line.getValue() > availableQuantity) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                        "productId", line.getKey(),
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

    /**
     * Sums quantities per product, in first-seen order, so a product split across several lines
     * is checked against stock once with its total. IDs are trimmed and lower-cased because the
     * inventory service matches product IDs ignoring case (p2 and P2 are the same product).
     */
    static Map<String, Integer> mergeQuantities(List<OrderRequest.OrderItemRequest> items) {
        Map<String, Integer> quantities = new LinkedHashMap<>();
        for (var item : items) {
            String productId = item.productId().trim().toLowerCase(Locale.ROOT);
            try {
                quantities.merge(productId, item.quantity(), Math::addExact);
            } catch (ArithmeticException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item quantity is too large.");
            }
        }
        return quantities;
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
