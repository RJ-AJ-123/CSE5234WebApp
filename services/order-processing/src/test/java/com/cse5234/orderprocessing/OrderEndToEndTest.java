package com.cse5234.orderprocessing;

import com.cse5234.orderprocessing.client.InventoryClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** POST /order-processing/order through the whole service into the H2 test database. */
@SpringBootTest
class OrderEndToEndTest {

    private static final List<String> TABLES =
            List.of("CUSTOMER_ORDER_LINE_ITEM", "CUSTOMER_ORDER", "PAYMENT_INFO", "SHIPPING_INFO");

    @MockitoBean
    private InventoryClient inventory;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcClient jdbc;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        TABLES.forEach(table -> jdbc.sql("DELETE FROM " + table).update());
        when(inventory.getItem("p2")).thenReturn(new InventoryClient.InventoryItem("Mechanical Keyboard", 20));
        when(inventory.getItem("p4")).thenReturn(new InventoryClient.InventoryItem("Noise-Cancelling Headphones", 10));
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void savesAValidOrderAndReturnsItsConfirmationNumber() throws Exception {
        String body = mvc.perform(order("""
                        [{"productId":"p2","quantity":2},{"productId":"p4","quantity":1},{"productId":"p2","quantity":1}]
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.confirmationNumber").value(org.hamcrest.Matchers.matchesPattern("CONF-\\d{6}")))
                .andReturn().getResponse().getContentAsString();

        long orderId = Long.parseLong(body.replaceAll("\\D", ""));
        assertThat(jdbc.sql("SELECT CUSTOMER_NAME FROM CUSTOMER_ORDER WHERE ID = :id").param("id", orderId)
                .query(String.class).single()).isEqualTo("Test User");
        assertThat(jdbc.sql("""
                        SELECT PRODUCT_ID, QUANTITY FROM CUSTOMER_ORDER_LINE_ITEM
                        WHERE CUSTOMER_ORDER_ID_FK = :id ORDER BY ID
                        """).param("id", orderId).query((rs, row) -> rs.getString(1) + "x" + rs.getInt(2)).list())
                .containsExactly("p2x3", "p4x1");
        assertThat(jdbc.sql("SELECT CARD_NUM FROM PAYMENT_INFO").query(String.class).single())
                .isEqualTo("************1111");
    }

    @Test
    void savesNothingWhenStockIsInsufficient() throws Exception {
        mvc.perform(order("[{\"productId\":\"p4\",\"quantity\":11}]"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.productId").value("p4"))
                .andExpect(jsonPath("$.availableQuantity").value(10));

        for (String table : TABLES) {
            assertThat(jdbc.sql("SELECT COUNT(*) FROM " + table).query(Long.class).single()).as(table).isZero();
        }
    }

    private static org.springframework.test.web.servlet.RequestBuilder order(String itemsJson) {
        return post("/order-processing/order").contentType(MediaType.APPLICATION_JSON).content("""
                {"items": %s,
                 "payment": {"cardNumber":"4111111111111111","expirationDate":"12/28","cvvCode":"123",
                             "cardHolderName":"Test User"},
                 "shipping": {"name":"Test User","addressLine1":"1 Main St","addressLine2":"",
                              "city":"Columbus","state":"OH","zip":"43210"}}
                """.formatted(itemsJson));
    }
}
