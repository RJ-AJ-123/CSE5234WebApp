package com.cse5234.orderprocessing.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;

/** HTTP client for communicating with the inventory-management service. */
@Component
public class InventoryClient {

    private final RestClient client;

    public InventoryClient(
            RestClient.Builder builder,
            @Value("${inventory.base-url}") String baseUrl
    ) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    /**
     * Returns the product's name and available stock (including zero);
     * OrderService decides whether the stock is sufficient.
     *
     * @throws ProductNotFoundException if inventory answers 404 (no such product)
     * @throws RestClientException if inventory cannot be reached, fails, or sends a bad response
     */
    public InventoryItem getItem(String productId) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("A product ID is required.");
        }

        // Item-by-ID endpoint; the response contains {"name": "...", "availableQuantity": 10, ...}.
        InventoryItem item = client.get()
                .uri("/inventory-management/inventory/items/{id}", productId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                // An unknown ID is the client's mistake, not an inventory outage.
                .onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(), (request, response) -> {
                    throw new ProductNotFoundException(productId);
                })
                .body(InventoryItem.class);

        if (item == null || item.availableQuantity() == null || item.availableQuantity() < 0) {
            throw new RestClientException("Inventory response must contain a non-negative availableQuantity.");
        }
        if (item.name() == null || item.name().isBlank()) {
            throw new RestClientException("Inventory response must contain a product name.");
        }
        if (item.price() == null || item.price().signum() < 0) {
            throw new RestClientException("Inventory response must contain a non-negative price.");
        }

        return item;
    }

    /**
     * Only the fields orders need, all required: the stock check, the line item's ITEM_NAME,
     * and the unit price used for the payment amount.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record InventoryItem(String name, Integer availableQuantity, BigDecimal price) {
    }

    /** Inventory has no product with this ID. Not a RestClientException, so it is never reported as 502. */
    public static class ProductNotFoundException extends RuntimeException {
        private final String productId;

        public ProductNotFoundException(String productId) {
            super("Product not found: " + productId);
            this.productId = productId;
        }

        public String productId() {
            return productId;
        }
    }
}
