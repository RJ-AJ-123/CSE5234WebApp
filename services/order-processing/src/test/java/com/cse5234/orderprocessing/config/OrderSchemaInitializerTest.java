package com.cse5234.orderprocessing.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DelegatingDataSource;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import javax.sql.DataSource;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderSchemaInitializerTest {

    private EmbeddedDatabase db;
    private JdbcClient jdbc;
    private OrderSchemaInitializer initializer;

    @BeforeEach
    void setUp() {
        db = new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .setName("schema-" + System.nanoTime() + ";MODE=MySQL")
                .build();
        jdbc = JdbcClient.create(db);
        initializer = new OrderSchemaInitializer(db);
    }

    @AfterEach
    void tearDown() {
        db.shutdown();
    }

    @Test
    void createsAllOrderTablesMatchingTheExpectedColumns() throws Exception {
        // No migration needed means db/order-schema.sql and EXPECTED_COLUMNS agree.
        assertThat(initializer.initialize()).isEmpty();

        for (String table : OrderSchemaInitializer.EXPECTED_COLUMNS.keySet()) {
            assertThat(jdbc.sql("SELECT COUNT(*) FROM " + table).query(Long.class).single()).isZero();
        }
    }

    @Test
    void canRunAgainWithoutChangingExistingRows() throws Exception {
        initializer.initialize();
        jdbc.sql("INSERT INTO CUSTOMER_ORDER (CUSTOMER_NAME) VALUES ('Test User')").update();

        assertThat(initializer.initialize()).isEmpty();
        assertThat(jdbc.sql("SELECT STATUS FROM CUSTOMER_ORDER").query(String.class).single()).isEqualTo("New");
    }

    @Test
    void addsProductIdToALineItemTableFromTheLabScriptAndKeepsOldData() throws Exception {
        jdbc.sql("""
                CREATE TABLE CUSTOMER_ORDER_LINE_ITEM (ID int auto_increment primary key, ITEM_NUMBER int,
                ITEM_NAME varchar(255), QUANTITY int, CUSTOMER_ORDER_ID_FK int)
                """).update();
        jdbc.sql("INSERT INTO CUSTOMER_ORDER_LINE_ITEM (ITEM_NUMBER, ITEM_NAME, QUANTITY) VALUES (1, 'Old', 1)")
                .update();

        assertThat(initializer.initialize()).containsExactly("CUSTOMER_ORDER_LINE_ITEM.PRODUCT_ID added");

        jdbc.sql("INSERT INTO CUSTOMER_ORDER_LINE_ITEM (PRODUCT_ID, ITEM_NAME, QUANTITY) VALUES ('p2', 'New', 2)")
                .update();
        assertThat(jdbc.sql("SELECT ITEM_NAME FROM CUSTOMER_ORDER_LINE_ITEM ORDER BY ID").query(String.class).list())
                .containsExactly("Old", "New");
    }

    @Test
    void widensTheLabScriptsThreeCharacterCvv() throws Exception {
        jdbc.sql("""
                CREATE TABLE PAYMENT_INFO (ID int auto_increment primary key, HOLDER_NAME varchar(255),
                CARD_NUM varchar(255), EXP_DATE varchar(255), CVV varchar(3))
                """).update();

        assertThat(initializer.initialize()).containsExactly("PAYMENT_INFO.CVV widened to varchar(4)");

        jdbc.sql("INSERT INTO PAYMENT_INFO (CVV) VALUES ('1234')").update();
        assertThat(jdbc.sql("SELECT CVV FROM PAYMENT_INFO").query(String.class).single()).isEqualTo("1234");
    }

    @Test
    void failsWhenAColumnIsStillMissing() throws Exception {
        initializer.initialize();
        jdbc.sql("ALTER TABLE CUSTOMER_ORDER_LINE_ITEM DROP COLUMN PRODUCT_ID").update();

        try (Connection conn = db.getConnection()) {
            assertThatThrownBy(() -> OrderSchemaInitializer.verify(conn, List.of()))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("CUSTOMER_ORDER_LINE_ITEM=[PRODUCT_ID missing]");
        }
    }

    @Test
    void startsWhenAnotherInstanceAddedTheColumnFirst() throws Exception {
        createLabScriptLineItemTable();
        // Simulates a concurrent cold start: the other instance adds PRODUCT_ID right before our
        // ALTER runs, so our ALTER fails with a duplicate-column error.
        DataSource racing = interceptingDdl(sql -> sql.contains("ADD COLUMN PRODUCT_ID"), statement -> {
            statement.execute("ALTER TABLE CUSTOMER_ORDER_LINE_ITEM ADD COLUMN PRODUCT_ID varchar(255)");
            return true;
        });

        assertThat(new OrderSchemaInitializer(racing).initialize()).isEmpty();
        try (Connection conn = db.getConnection()) {
            OrderSchemaInitializer.verify(conn, List.of());
        }
    }

    @Test
    void failsWhenWideningFailsAndTheColumnIsStillNarrow() {
        jdbc.sql("""
                CREATE TABLE PAYMENT_INFO (ID int auto_increment primary key, HOLDER_NAME varchar(255),
                CARD_NUM varchar(255), EXP_DATE varchar(255), CVV varchar(3))
                """).update();
        DataSource noAlter = interceptingDdl(sql -> sql.contains("MODIFY COLUMN CVV"), statement -> false);

        assertThatThrownBy(() -> new OrderSchemaInitializer(noAlter).initialize())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("PAYMENT_INFO=[CVV narrower than varchar(4)]")
                .hasMessageContaining("failed changes");
    }

    private void createLabScriptLineItemTable() {
        jdbc.sql("""
                CREATE TABLE CUSTOMER_ORDER_LINE_ITEM (ID int auto_increment primary key, ITEM_NUMBER int,
                ITEM_NAME varchar(255), QUANTITY int, CUSTOMER_ORDER_ID_FK int)
                """).update();
    }

    /** What to do before a matching statement; returning false skips running the real statement. */
    private interface BeforeDdl {
        boolean run(Statement statement) throws SQLException;
    }

    /**
     * Wraps the test database so a matching DDL statement first runs {@code before}, then fails
     * like a concurrent change would (the real statement runs and throws, or a generic error).
     */
    private DataSource interceptingDdl(Predicate<String> matches, BeforeDdl before) {
        return new DelegatingDataSource(db) {
            @Override
            public Connection getConnection() throws SQLException {
                Connection real = super.getConnection();
                return (Connection) Proxy.newProxyInstance(getClass().getClassLoader(),
                        new Class<?>[] {Connection.class}, (proxy, method, args) -> {
                            Object result = invoke(method, real, args);
                            if (!method.getName().equals("createStatement")) {
                                return result;
                            }
                            Statement statement = (Statement) result;
                            return Proxy.newProxyInstance(getClass().getClassLoader(),
                                    new Class<?>[] {Statement.class}, (sProxy, sMethod, sArgs) -> {
                                        if (sMethod.getName().equals("execute") && sArgs != null
                                                && sArgs[0] instanceof String sql && matches.test(sql)) {
                                            if (before.run(statement)) {
                                                return statement.execute(sql);
                                            }
                                            throw new SQLException("simulated DDL failure: " + sql);
                                        }
                                        return invoke(sMethod, statement, sArgs);
                                    });
                        });
            }
        };
    }

    private static Object invoke(java.lang.reflect.Method method, Object target, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException exception) {
            throw exception.getCause();
        }
    }
}
