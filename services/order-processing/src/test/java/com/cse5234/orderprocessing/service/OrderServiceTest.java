package com.cse5234.orderprocessing.service;

import com.cse5234.orderprocessing.client.InventoryClient;
import com.cse5234.orderprocessing.dto.OrderRequest;
import com.cse5234.orderprocessing.dto.OrderRequest.OrderItemRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderServiceTest {

    private InventoryClient inventory;
    private OrderService service;

    @BeforeEach
    void setUp() {
        inventory = mock(InventoryClient.class);
        when(inventory.getItem("p4")).thenReturn(new InventoryClient.InventoryItem("Noise-Cancelling Headphones", 10));
        when(inventory.getItem("p2")).thenReturn(new InventoryClient.InventoryItem("Mechanical Keyboard", 20));
        service = new OrderService(inventory);
    }

    @Test
    void rejectsTheSameProductSplitAcrossLinesWhenTheTotalExceedsStock() {
        ResponseEntity<Map<String, Object>> response =
                service.processOrder(order(new OrderItemRequest("p4", 6), new OrderItemRequest("p4", 6)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).containsEntry("productId", "p4").containsEntry("availableQuantity", 10);
        verify(inventory, times(1)).getItem("p4");
    }

    @Test
    void treatsProductIdsThatDifferOnlyInCaseAsOneProduct() {
        ResponseEntity<Map<String, Object>> response =
                service.processOrder(order(new OrderItemRequest("p4", 6), new OrderItemRequest(" P4 ", 5)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        verify(inventory, times(1)).getItem("p4");
    }

    @Test
    void acceptsMergedQuantitiesWithinStock() {
        ResponseEntity<Map<String, Object>> response = service.processOrder(order(
                new OrderItemRequest("p4", 6), new OrderItemRequest("p2", 1), new OrderItemRequest("p4", 4)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(inventory, times(1)).getItem("p4");
        verify(inventory, times(1)).getItem("p2");
    }

    @Test
    void mergeKeepsFirstSeenOrder() {
        assertThat(OrderService.mergeQuantities(List.of(
                new OrderItemRequest("p2", 1), new OrderItemRequest("p4", 2), new OrderItemRequest("p2", 3))))
                .containsExactly(Map.entry("p2", 4), Map.entry("p4", 2));
    }

    @Test
    void rejectsATotalQuantityThatOverflows() {
        assertThatThrownBy(() -> service.processOrder(order(
                new OrderItemRequest("p4", Integer.MAX_VALUE), new OrderItemRequest("p4", 1))))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("400");
    }

    private static OrderRequest order(OrderItemRequest... items) {
        return new OrderRequest(List.of(items),
                new OrderRequest.PaymentRequest("4111111111111111", "12/28", "123", "Test User"),
                new OrderRequest.ShippingRequest("Test User", "1 Main St", "", "Columbus", "OH", "43210"));
    }
}
