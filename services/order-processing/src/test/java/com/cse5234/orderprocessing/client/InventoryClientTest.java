package com.cse5234.orderprocessing.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class InventoryClientTest {

    private static final String BASE_URL = "http://inventory.test";
    private static final String ITEM_URL = BASE_URL + "/inventory-management/inventory/items/p2";

    private MockRestServiceServer server;
    private InventoryClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new InventoryClient(builder, BASE_URL);
    }

    @Test
    void readsTheNameAndAvailableQuantity() {
        server.expect(requestTo(ITEM_URL)).andRespond(withSuccess("""
                {"id":"p2","name":"Mechanical Keyboard","price":89.99,"availableQuantity":20,
                 "imageUrl":"placeholder2.png","categoryId":"input-devices"}
                """, MediaType.APPLICATION_JSON));

        InventoryClient.InventoryItem item = client.getItem("p2");

        assertThat(item.name()).isEqualTo("Mechanical Keyboard");
        assertThat(item.availableQuantity()).isEqualTo(20);
        server.verify();
    }

    @Test
    void rejectsAResponseWithoutAName() {
        server.expect(requestTo(ITEM_URL))
                .andRespond(withSuccess("{\"id\":\"p2\",\"availableQuantity\":20}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.getItem("p2")).isInstanceOf(RestClientException.class);
    }

    @Test
    void rejectsAResponseWithABlankName() {
        server.expect(requestTo(ITEM_URL))
                .andRespond(withSuccess("{\"id\":\"p2\",\"name\":\"  \",\"availableQuantity\":20}",
                        MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.getItem("p2")).isInstanceOf(RestClientException.class);
    }

    @Test
    void rejectsAResponseWithoutAvailableQuantity() {
        server.expect(requestTo(ITEM_URL))
                .andRespond(withSuccess("{\"id\":\"p2\",\"name\":\"Mechanical Keyboard\"}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.getItem("p2")).isInstanceOf(RestClientException.class);
    }
}
