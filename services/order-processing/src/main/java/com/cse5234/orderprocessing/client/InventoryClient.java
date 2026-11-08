package com.cse5234.orderprocessing.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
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
}
