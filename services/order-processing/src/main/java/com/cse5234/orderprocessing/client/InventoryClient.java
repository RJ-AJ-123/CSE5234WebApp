package com.cse5234.orderprocessing.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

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

    /** Returns available stock, including zero; OrderService decides whether it is sufficient. */
    public int getAvailableQuantity(String productId) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("A product ID is required.");
        }

        // Lab 7's item-by-ID endpoint; the response contains {"availableQuantity": 10, ...}.
        InventoryItem item = client.get()
                .uri("/inventory-management/inventory/items/{id}", productId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(InventoryItem.class);

        if (item == null || item.availableQuantity() == null || item.availableQuantity() < 0) {
            throw new RestClientException("Inventory response must contain a non-negative availableQuantity.");
        }

        return item.availableQuantity();
    }

    /** Only the stock field is needed for this check; other product fields are ignored. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record InventoryItem(Integer availableQuantity) {
    }
}
