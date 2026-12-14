package com.cse5234.orderprocessing.service;

import com.cse5234.orderprocessing.client.InventoryClient;
import com.cse5234.orderprocessing.client.InventoryClient.InventoryItem;
import com.cse5234.orderprocessing.client.PaymentClient;
import com.cse5234.orderprocessing.dto.OrderRequest;
import com.cse5234.orderprocessing.dto.OrderRequest.OrderItemRequest;
import com.cse5234.orderprocessing.dto.OrderRequest.PaymentRequest;
import com.cse5234.orderprocessing.dto.OrderRequest.ShippingRequest;
import com.cse5234.orderprocessing.event.ShippingEventPublisher;
import com.cse5234.orderprocessing.repository.OrderRepository.OrderLine;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Request validation, stock checks and error mapping in OrderService, with its collaborators mocked. */
class OrderServiceTest {

    private static final PaymentRequest CARD = new PaymentRequest("4111111111111111", "12/30", "123", "Ada Lovelace");
    private static final ShippingRequest ADDRESS = new ShippingRequest("Ada Lovelace", "281 W Lane Ave", null, "Columbus", "OH", "43210", "ada@example.com");

    private final InventoryClient inventory = mock(InventoryClient.class);
    private final OrderPlacementService placement = mock(OrderPlacementService.class);
    private final ShippingEventPublisher shipping = mock(ShippingEventPublisher.class);
    private final OrderService service = new OrderService(inventory, placement, shipping);

    private static OrderRequest order(OrderItemRequest... items) {
        return new OrderRequest(Arrays.asList(items), CARD, ADDRESS);
    }

    private static OrderItemRequest item(String id, Integer qty) {
        return new OrderItemRequest(id, qty);
    }

    private void stock(String id, String name, int available, String price) {
        when(inventory.getItem(id)).thenReturn(new InventoryItem(name, available, new BigDecimal(price)));
    }

    @Test
    void successfulOrderChargesTheCatalogTotalAndReturnsAConfirmationNumber() {
        stock("tessera-01", "Jacket", 15, "68.00");
        stock("tessera-07", "Locket", 12, "24.50");
        when(placement.place(any(), anyList(), any())).thenReturn(42L);

        ResponseEntity<Map<String, Object>> response =
                service.processOrder(order(item("tessera-01", 2), item("tessera-07", 3)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("confirmationNumber", "CONF-000042");
        verify(placement).place(any(), eq(List.of(
                new OrderLine("tessera-01", "Jacket", 2, new BigDecimal("68.00"), new BigDecimal("136.00")),
                new OrderLine("tessera-07", "Locket", 3, new BigDecimal("24.50"), new BigDecimal("73.50")))),
                eq(new BigDecimal("209.50")));
        verify(shipping).publish(eq("CONF-000042"), eq(ADDRESS), anyList());
    }

    @Test
    void duplicateLinesForTheSameProductAreCheckedAgainstStockTogether() {
        stock("tessera-06", "Bag", 2, "42.00");

        ResponseEntity<Map<String, Object>> response =
                service.processOrder(order(item("tessera-06", 1), item("TESSERA-06 ", 2)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).containsEntry("productId", "tessera-06").containsEntry("availableQuantity", 2);
        verifyNoInteractions(placement, shipping);
    }

    @Test
    void oneShortItemRejectsTheWholeOrderBeforeAnyStockOrPaymentChange() {
        stock("tessera-01", "Jacket", 15, "68.00");
        stock("tessera-10", "Bracelet", 0, "19.00");

        ResponseEntity<Map<String, Object>> response =
                service.processOrder(order(item("tessera-01", 1), item("tessera-10", 1)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).containsEntry("productId", "tessera-10");
        verifyNoInteractions(placement, shipping);
    }

    @Test
    void stockTakenByAConcurrentBuyerIsAlsoA409() {
        stock("tessera-01", "Jacket", 1, "68.00");
        when(placement.place(any(), anyList(), any())).thenThrow(new StockShortageException("tessera-01", 0));

        ResponseEntity<Map<String, Object>> response = service.processOrder(order(item("tessera-01", 1)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).containsEntry("availableQuantity", 0);
        verifyNoInteractions(shipping);
    }

    @Test
    void declinedPaymentIs402() {
        stock("tessera-01", "Jacket", 5, "68.00");
        when(placement.place(any(), anyList(), any())).thenThrow(new PaymentClient.PaymentDeclinedException());

        assertStatus(order(item("tessera-01", 1)), HttpStatus.PAYMENT_REQUIRED);
        verifyNoInteractions(shipping);
    }

    @Test
    void unknownProductIs400NamingTheProductBeforeAnyStockOrPaymentChange() {
        stock("tessera-01", "Jacket", 5, "68.00");
        when(inventory.getItem("no-such-item")).thenThrow(new InventoryClient.ProductNotFoundException("no-such-item"));

        ResponseEntity<Map<String, Object>> response =
                service.processOrder(order(item("tessera-01", 1), item("no-such-item", 1)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody())
                .containsEntry("productId", "no-such-item")
                .containsEntry("message", "Product not found: no-such-item");
        verifyNoInteractions(placement, shipping);
    }

    @Test
    void unreachableInventoryIs502() {
        when(inventory.getItem(anyString())).thenThrow(new RestClientException("down"));

        assertStatus(order(item("tessera-01", 1)), HttpStatus.BAD_GATEWAY);
    }

    @Test
    void shippingFailureDoesNotFailACommittedOrder() {
        stock("tessera-01", "Jacket", 5, "68.00");
        when(placement.place(any(), anyList(), any())).thenReturn(7L);
        doThrow(new IllegalStateException("EventBridge down")).when(shipping).publish(anyString(), any(), anyList());

        ResponseEntity<Map<String, Object>> response = service.processOrder(order(item("tessera-01", 1)));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("confirmationNumber", "CONF-000007");
    }

    @Test
    void invalidRequestsAre400WithoutCallingInventory() {
        assertStatus(new OrderRequest(List.of(), CARD, ADDRESS), HttpStatus.BAD_REQUEST);
        assertStatus(order(item("tessera-01", 0)), HttpStatus.BAD_REQUEST);
        assertStatus(order(item(" ", 1)), HttpStatus.BAD_REQUEST);
        assertStatus(new OrderRequest(List.of(item("tessera-01", 1)),
                new PaymentRequest("4111111111111111", "12/30", "", "Ada"), ADDRESS), HttpStatus.BAD_REQUEST);
        assertStatus(new OrderRequest(List.of(item("tessera-01", 1)), CARD,
                new ShippingRequest("Ada", "1 Main St", null, "Columbus", "OH", "", "ada@example.com")), HttpStatus.BAD_REQUEST);
        verify(inventory, never()).getItem(anyString());
    }

    @Test
    void malformedEmailIs400ButAMissingEmailIsAccepted() {
        assertStatus(new OrderRequest(List.of(item("tessera-01", 1)), CARD,
                new ShippingRequest("Ada", "1 Main St", null, "Columbus", "OH", "43210", "ada@example")), HttpStatus.BAD_REQUEST);
        assertStatus(new OrderRequest(List.of(item("tessera-01", 1)), CARD,
                new ShippingRequest("Ada", "1 Main St", null, "Columbus", "OH", "43210", "ada @example.com")), HttpStatus.BAD_REQUEST);
        verify(inventory, never()).getItem(anyString());

        stock("tessera-01", "Jacket", 5, "68.00");
        when(placement.place(any(), anyList(), any())).thenReturn(8L);
        ResponseEntity<Map<String, Object>> response = service.processOrder(new OrderRequest(List.of(item("tessera-01", 1)), CARD,
                new ShippingRequest("Ada", "1 Main St", null, "Columbus", "OH", "43210", null)));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void quantitiesAreMergedCaseInsensitivelyInFirstSeenOrder() {
        Map<String, Integer> merged = OrderService.mergeQuantities(List.of(
                item("P2", 1), item("p1", 2), item(" p2", 3)));

        assertThat(merged).containsExactly(Map.entry("p2", 4), Map.entry("p1", 2));
    }

    @Test
    void quantityOverflowIs400() {
        assertThatThrownBy(() -> OrderService.mergeQuantities(List.of(
                item("p1", Integer.MAX_VALUE), item("p1", 1))))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void confirmationNumberIsZeroPadded() {
        assertThat(OrderService.confirmationNumber(42)).isEqualTo("CONF-000042");
        assertThat(OrderService.confirmationNumber(1234567)).isEqualTo("CONF-1234567");
    }

    private void assertStatus(OrderRequest request, HttpStatus expected) {
        assertThatThrownBy(() -> service.processOrder(request))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }
}
