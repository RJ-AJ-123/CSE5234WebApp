package com.cse5234.orderprocessing.repository;

import com.cse5234.orderprocessing.dto.OrderRequest.PaymentRequest;
import com.cse5234.orderprocessing.dto.OrderRequest.ShippingRequest;
import com.cse5234.orderprocessing.repository.OrderRepository.OrderLine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Runs against the H2 test database, with the tables created by OrderSchemaInitializer. */
@SpringBootTest
class OrderRepositoryTest {

    private static final ShippingRequest SHIPPING =
            new ShippingRequest("Test User", "1 Main St", "Apt 2", "Columbus", "OH", "43210");
    private static final PaymentRequest PAYMENT =
            new PaymentRequest("4111111111111111", "12/28", "1234", "Test User");

    @Autowired
    private OrderRepository repository;

    @Autowired
    private JdbcClient jdbc;

    @BeforeEach
    void clearTables() {
        for (String table : List.of("CUSTOMER_ORDER_LINE_ITEM", "CUSTOMER_ORDER", "PAYMENT_INFO", "SHIPPING_INFO")) {
            jdbc.sql("DELETE FROM " + table).update();
        }
    }

    @Test
    void savesTheOrderAcrossAllFourTablesWithLinkedIds() {
        long orderId = repository.save(SHIPPING, PAYMENT, List.of(
                new OrderLine("p4", "Noise-Cancelling Headphones", 2),
                new OrderLine("p2", "Mechanical Keyboard", 1)));

        Map<String, Object> order = jdbc.sql("SELECT * FROM CUSTOMER_ORDER WHERE ID = :id")
                .param("id", orderId).query().singleRow();
        assertThat(order).containsEntry("CUSTOMER_NAME", "Test User").containsEntry("STATUS", "New");

        assertThat(jdbc.sql("SELECT ADDRESS1, ADDRESS2, CITY, STATE, POSTAL_CODE FROM SHIPPING_INFO WHERE ID = :id")
                .param("id", order.get("SHIPPING_INFO_ID_FK")).query().singleRow())
                .containsEntry("ADDRESS1", "1 Main St").containsEntry("ADDRESS2", "Apt 2")
                .containsEntry("CITY", "Columbus").containsEntry("STATE", "OH").containsEntry("POSTAL_CODE", "43210");

        assertThat(jdbc.sql("SELECT HOLDER_NAME, CARD_NUM, EXP_DATE, CVV FROM PAYMENT_INFO WHERE ID = :id")
                .param("id", order.get("PAYMENT_INFO_ID_FK")).query().singleRow())
                .containsEntry("HOLDER_NAME", "Test User").containsEntry("CARD_NUM", "************1111")
                .containsEntry("EXP_DATE", "12/28").containsEntry("CVV", null);

        assertThat(jdbc.sql("""
                        SELECT PRODUCT_ID, ITEM_NAME, QUANTITY FROM CUSTOMER_ORDER_LINE_ITEM
                        WHERE CUSTOMER_ORDER_ID_FK = :id ORDER BY ID
                        """).param("id", orderId).query().listOfRows())
                .containsExactly(
                        Map.of("PRODUCT_ID", "p4", "ITEM_NAME", "Noise-Cancelling Headphones", "QUANTITY", 2),
                        Map.of("PRODUCT_ID", "p2", "ITEM_NAME", "Mechanical Keyboard", "QUANTITY", 1));
    }

    @Test
    void masksCardNumbersToTheLastFourDigits() {
        assertThat(OrderRepository.maskCardNumber("4111 1111 1111 1111")).isEqualTo("************1111");
        assertThat(OrderRepository.maskCardNumber("378282246310005")).isEqualTo("***********0005");
        assertThat(OrderRepository.maskCardNumber("123")).isEqualTo("***");
    }

    @Test
    void rollsBackEveryTableWhenALineItemFails() {
        // A product ID longer than varchar(255) makes the last insert fail.
        List<OrderLine> lines = List.of(
                new OrderLine("p4", "Noise-Cancelling Headphones", 1),
                new OrderLine("x".repeat(300), "Too long", 1));

        assertThatThrownBy(() -> repository.save(SHIPPING, PAYMENT, lines)).isInstanceOf(DataAccessException.class);

        for (String table : List.of("SHIPPING_INFO", "PAYMENT_INFO", "CUSTOMER_ORDER", "CUSTOMER_ORDER_LINE_ITEM")) {
            assertThat(jdbc.sql("SELECT COUNT(*) FROM " + table).query(Long.class).single()).as(table).isZero();
        }
    }
}
