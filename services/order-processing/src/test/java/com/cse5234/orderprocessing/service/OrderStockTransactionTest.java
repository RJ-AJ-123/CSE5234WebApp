package com.cse5234.orderprocessing.service;

import com.cse5234.orderprocessing.client.InventoryClient;
import com.cse5234.orderprocessing.client.PaymentClient;
import com.cse5234.orderprocessing.dto.OrderRequest;
import com.cse5234.orderprocessing.dto.OrderRequest.OrderItemRequest;
import com.cse5234.orderprocessing.dto.OrderRequest.PaymentRequest;
import com.cse5234.orderprocessing.dto.OrderRequest.ShippingRequest;
import com.cse5234.orderprocessing.event.ShippingEventPublisher;
import com.cse5234.orderprocessing.mapper.OrderMapper;
import com.cse5234.orderprocessing.repository.OrderRepository;
import org.apache.ibatis.session.SqlSessionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Real MyBatis SQL and Spring transactions; no AWS, real payments or production database. */
class OrderStockTransactionTest {
    private static AnnotationConfigApplicationContext context;
    private JdbcTemplate db;
    private OrderService service;
    private InventoryClient inventory;
    private PaymentClient payment;
    private ShippingEventPublisher shipping;

    @BeforeAll
    static void start() {
        context = new AnnotationConfigApplicationContext(Config.class);
    }

    @AfterAll
    static void stop() {
        context.close();
    }

    @BeforeEach
    void resetDatabase() {
        DataSource source = context.getBean(DataSource.class);
        new ResourceDatabasePopulator(new ClassPathResource("checkout-schema.sql")).execute(source);
        db = new JdbcTemplate(source);
        service = context.getBean(OrderService.class);
        inventory = context.getBean(InventoryClient.class);
        payment = context.getBean(PaymentClient.class);
        shipping = context.getBean(ShippingEventPublisher.class);
        reset(inventory, payment, shipping);
        db.update("INSERT INTO ITEM VALUES ('p1', 10), ('p2', 10)");
        when(inventory.getItem(anyString())).thenReturn(new InventoryClient.InventoryItem("Item", 10, new BigDecimal("12.00")));
        when(payment.pay(any(), any())).thenReturn("test-token");
    }

    @Test
    void successCommitsStockBeforeShippingAndLegacyBatchSkipsIt() {
        doAnswer(invocation -> {
            assertFalse(TransactionSynchronizationManager.isActualTransactionActive());
            assertEquals(7, stock("p1"));
            assertEquals(1, count("CUSTOMER_ORDER"));
            return null;
        }).when(shipping).publish(anyString(), any(), anyList());

        assertEquals(200, service.processOrder(order(new OrderItemRequest("p1", 3))).getStatusCode().value());
        assertEquals(7, stock("p1"));
        assertEquals("Processed", db.queryForObject("SELECT STATUS FROM CUSTOMER_ORDER", String.class));
        assertEquals(0, db.queryForObject("SELECT COUNT(*) FROM CUSTOMER_ORDER WHERE STATUS = 'New'", Integer.class));
        verify(payment).pay(any(), eq(new BigDecimal("36.00")));
        verify(shipping).publish(anyString(), any(), anyList());
    }

    @Test
    void successSavesConfirmationNumberTotalAndLinePrices() {
        when(inventory.getItem("p2")).thenReturn(new InventoryClient.InventoryItem("Other", 10, new BigDecimal("4.25")));

        var response = service.processOrder(order(new OrderItemRequest("p1", 3), new OrderItemRequest("p2", 2)));

        assertEquals(200, response.getStatusCode().value());
        var saved = db.queryForMap("SELECT ID, CONFIRMATION_NUMBER, TOTAL_PRICE, CUSTOMER_EMAIL FROM CUSTOMER_ORDER");
        assertEquals("buyer@example.com", saved.get("CUSTOMER_EMAIL"));
        assertEquals(response.getBody().get("confirmationNumber"), saved.get("CONFIRMATION_NUMBER"));
        assertEquals(OrderService.confirmationNumber(((Number) saved.get("ID")).longValue()), saved.get("CONFIRMATION_NUMBER"));
        assertEquals(new BigDecimal("44.50"), saved.get("TOTAL_PRICE"));
        var lines = db.queryForList("SELECT PRODUCT_ID, UNIT_PRICE, LINE_TOTAL FROM CUSTOMER_ORDER_LINE_ITEM ORDER BY PRODUCT_ID");
        assertEquals(2, lines.size());
        assertEquals(new BigDecimal("12.00"), lines.get(0).get("UNIT_PRICE"));
        assertEquals(new BigDecimal("36.00"), lines.get(0).get("LINE_TOTAL"));
        assertEquals(new BigDecimal("4.25"), lines.get(1).get("UNIT_PRICE"));
        assertEquals(new BigDecimal("8.50"), lines.get(1).get("LINE_TOTAL"));
        verify(payment).pay(any(), eq(new BigDecimal("44.50")));
    }

    @Test
    void staleInventoryResponseReturns409BeforePaymentAndRollsBackOtherItems() {
        db.update("UPDATE ITEM SET AVAILABLE_QUANTITY = 0 WHERE PRODUCT_ID = 'p2'");
        var response = service.processOrder(order(new OrderItemRequest("p2", 1), new OrderItemRequest("p1", 2)));
        assertEquals(409, response.getStatusCode().value());
        assertEquals("p2", response.getBody().get("productId"));
        assertEquals(0, response.getBody().get("availableQuantity"));
        assertEquals(10, stock("p1"));
        assertEquals(0, count("CUSTOMER_ORDER"));
        verifyNoInteractions(payment, shipping);
    }

    @Test
    void declinedPaymentRestoresAllStockAndCreatesNoOrder() {
        when(payment.pay(any(), any())).thenThrow(new PaymentClient.PaymentDeclinedException());
        var failure = assertThrows(ResponseStatusException.class,
                () -> service.processOrder(order(new OrderItemRequest("p1", 2), new OrderItemRequest("p2", 3))));
        assertEquals(402, failure.getStatusCode().value());
        assertEquals(10, stock("p1"));
        assertEquals(10, stock("p2"));
        assertEquals(0, count("CUSTOMER_ORDER"));
        verifyNoInteractions(shipping);
    }

    @Test
    void paymentTransportFailureRestoresStock() {
        when(payment.pay(any(), any())).thenThrow(new RestClientException("test timeout"));
        var failure = assertThrows(ResponseStatusException.class,
                () -> service.processOrder(order(new OrderItemRequest("p1", 2))));
        assertEquals(502, failure.getStatusCode().value());
        assertEquals(10, stock("p1"));
        assertEquals(0, count("CUSTOMER_ORDER"));
        verifyNoInteractions(shipping);
    }

    @Test
    void lineInsertFailureRollsBackStockAndAllPartialOrderRows() {
        db.execute("ALTER TABLE CUSTOMER_ORDER_LINE_ITEM ADD CONSTRAINT TEST_FAILURE CHECK (QUANTITY < 2)");
        var failure = assertThrows(ResponseStatusException.class,
                () -> service.processOrder(order(new OrderItemRequest("p1", 2))));
        assertEquals(500, failure.getStatusCode().value());
        assertEquals(10, stock("p1"));
        assertEquals(0, count("SHIPPING_INFO"));
        assertEquals(0, count("CUSTOMER_ORDER"));
        assertEquals(0, count("CUSTOMER_ORDER_LINE_ITEM"));
        // The independent payment did happen; rollback cannot refund it. It requires reconciliation.
        verify(payment).pay(any(), any());
        verifyNoInteractions(shipping);
    }

    @Test
    void stockPaymentAndOrderRowsRunInOneTransactionThatOthersCannotSeeUntilCommit() {
        DataSource source = context.getBean(DataSource.class);
        when(payment.pay(any(), any())).thenAnswer(invocation -> {
            // Inside the checkout: one active transaction, stock already deducted on its connection.
            assertTrue(TransactionSynchronizationManager.isActualTransactionActive());
            assertEquals(8, stock("p1"));
            // Another connection still sees the committed state: nothing is visible before commit.
            try (var other = source.getConnection();
                 var rs = other.createStatement().executeQuery(
                         "SELECT AVAILABLE_QUANTITY FROM ITEM WHERE PRODUCT_ID = 'p1'")) {
                assertTrue(rs.next());
                assertEquals(10, rs.getInt(1));
            }
            return "test-token";
        });

        assertEquals(200, service.processOrder(order(new OrderItemRequest("p1", 2))).getStatusCode().value());
        assertEquals(8, stock("p1"));
        assertEquals(1, count("SHIPPING_INFO"));
        assertEquals(1, count("CUSTOMER_ORDER"));
        assertEquals(1, count("CUSTOMER_ORDER_LINE_ITEM"));
    }

    @Test
    void failureOnTheLastWriteRollsBackStockShippingOrderAndLines() {
        // The confirmation number is the last statement of the checkout; make only that step fail.
        db.execute("ALTER TABLE CUSTOMER_ORDER ADD CONSTRAINT TEST_NO_NUMBER CHECK (CONFIRMATION_NUMBER IS NULL)");
        var failure = assertThrows(ResponseStatusException.class,
                () -> service.processOrder(order(new OrderItemRequest("p1", 2), new OrderItemRequest("p2", 1))));
        assertEquals(500, failure.getStatusCode().value());
        assertEquals(10, stock("p1"));
        assertEquals(10, stock("p2"));
        assertEquals(0, count("SHIPPING_INFO"));
        assertEquals(0, count("CUSTOMER_ORDER"));
        assertEquals(0, count("CUSTOMER_ORDER_LINE_ITEM"));
        verifyNoInteractions(shipping);
    }

    @Test
    void eventFailureDoesNotUndoCommittedOrderOrStock() {
        doThrow(new IllegalStateException("test event failure")).when(shipping).publish(anyString(), any(), anyList());
        assertEquals(200, service.processOrder(order(new OrderItemRequest("p1", 2))).getStatusCode().value());
        assertEquals(8, stock("p1"));
        assertEquals(1, count("CUSTOMER_ORDER"));
    }

    @Test
    void concurrentBuyersCannotBothPayForTheLastItem() throws Exception {
        db.update("UPDATE ITEM SET AVAILABLE_QUANTITY = 1 WHERE PRODUCT_ID = 'p1'");
        CyclicBarrier bothCheckedOldStock = new CyclicBarrier(2);
        when(inventory.getItem("p1")).thenAnswer(invocation -> {
            bothCheckedOldStock.await(5, TimeUnit.SECONDS);
            return new InventoryClient.InventoryItem("Item", 1, new BigDecimal("12.00"));
        });
        try (var threads = Executors.newFixedThreadPool(2)) {
            var first = threads.submit(() -> service.processOrder(order(new OrderItemRequest("p1", 1))));
            var second = threads.submit(() -> service.processOrder(order(new OrderItemRequest("p1", 1))));
            var statuses = List.of(first.get(10, TimeUnit.SECONDS).getStatusCode().value(),
                    second.get(10, TimeUnit.SECONDS).getStatusCode().value()).stream().sorted().toList();
            assertEquals(List.of(200, 409), statuses);
        }
        assertEquals(0, stock("p1"));
        assertEquals(1, count("CUSTOMER_ORDER"));
        verify(payment, times(1)).pay(any(), any());
        verify(shipping, times(1)).publish(anyString(), any(), anyList());
    }

    private int stock(String id) {
        return db.queryForObject("SELECT AVAILABLE_QUANTITY FROM ITEM WHERE PRODUCT_ID = ?", Integer.class, id);
    }

    private int count(String table) {
        return db.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    private OrderRequest order(OrderItemRequest... items) {
        return new OrderRequest(List.of(items), new PaymentRequest("test-card", "12/30", "123", "Test Buyer"),
                new ShippingRequest("Test Buyer", "123 Test St", "", "Columbus", "OH", "43210", "buyer@example.com"));
    }

    @Configuration
    @EnableTransactionManagement
    @MapperScan(basePackageClasses = OrderMapper.class)
    static class Config {
        @Bean DataSource dataSource() {
            var source = new JdbcDataSource();
            source.setURL("jdbc:h2:mem:checkout;MODE=MySQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=5000");
            return source;
        }
        @Bean SqlSessionFactory sqlSessionFactory(DataSource source) throws Exception {
            var factory = new SqlSessionFactoryBean();
            factory.setDataSource(source);
            factory.setMapperLocations(new ClassPathResource("mapper/OrderMapper.xml"));
            return factory.getObject();
        }
        @Bean PlatformTransactionManager transactionManager(DataSource source) {
            return new DataSourceTransactionManager(source);
        }
        @Bean PaymentClient paymentClient() { return mock(PaymentClient.class); }
        @Bean InventoryClient inventoryClient() { return mock(InventoryClient.class); }
        @Bean ShippingEventPublisher shippingEventPublisher() { return mock(ShippingEventPublisher.class); }
        @Bean OrderRepository repository(OrderMapper mapper) { return new OrderRepository(mapper); }
        @Bean OrderPlacementService placement(OrderMapper mapper, OrderRepository repository, PaymentClient payment) {
            return new OrderPlacementService(mapper, repository, payment);
        }
        @Bean OrderService orderService(InventoryClient inventory, OrderPlacementService placement, ShippingEventPublisher shipping) {
            return new OrderService(inventory, placement, shipping);
        }
    }
}
