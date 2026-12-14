package com.cse5234.orderprocessing.client;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** How inventory HTTP answers are mapped, against a mock server (no network). */
class InventoryClientTest {

    private static final String URL = "http://inventory.test/inventory-management/inventory/items/";

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final InventoryClient client = new InventoryClient(builder, "http://inventory.test");

    @Test
    void returnsTheItem() {
        server.expect(requestTo(URL + "tessera-01")).andRespond(withSuccess(
                "{\"name\":\"Jacket\",\"availableQuantity\":5,\"price\":68.00}", MediaType.APPLICATION_JSON));

        assertThat(client.getItem("tessera-01"))
                .isEqualTo(new InventoryClient.InventoryItem("Jacket", 5, new BigDecimal("68.00")));
    }

    @Test
    void unknownProductIsProductNotFoundNotATransportError() {
        server.expect(requestTo(URL + "nope")).andRespond(withStatus(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_JSON).body("{\"error\":\"Item not found: nope\"}"));

        assertThatThrownBy(() -> client.getItem("nope"))
                .isInstanceOf(InventoryClient.ProductNotFoundException.class)
                .isNotInstanceOf(RestClientException.class)
                .hasMessage("Product not found: nope");
    }

    @Test
    void serverErrorIsStillATransportError() {
        server.expect(requestTo(URL + "tessera-01")).andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThatThrownBy(() -> client.getItem("tessera-01")).isInstanceOf(RestClientException.class);
    }
}
