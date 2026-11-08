package com.cse5234.orderprocessing.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Lab 9 schema change, applied at startup like Lab 8's InventoryDataInitializer, so nobody has
 * to connect to RDS by hand. Same change as database/migrations/002_payment_token.sql:
 * <ol>
 *   <li>adds CUSTOMER_ORDER.PAYMENT_CONFIRMATION_TOKEN if it is missing,</li>
 *   <li>makes CUSTOMER_ORDER.PAYMENT_INFO_ID_FK nullable if it is not.</li>
 * </ol>
 * Each step is skipped when already done and no rows are changed. Set ORDER_SCHEMA_INIT=false
 * to turn it off.
 */
@Component
@ConditionalOnProperty(name = "order.schema-init", havingValue = "true", matchIfMissing = true)
public class OrderSchemaInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(OrderSchemaInitializer.class);

    private static final String COLUMN_QUERY = """
            SELECT IS_NULLABLE FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'CUSTOMER_ORDER' AND COLUMN_NAME = ?""";

    private final DataSource dataSource;

    public OrderSchemaInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) throws SQLException {
        try (Connection conn = dataSource.getConnection()) {
            if (nullable(conn, "PAYMENT_CONFIRMATION_TOKEN") == null) {
                log.info("Adding column CUSTOMER_ORDER.PAYMENT_CONFIRMATION_TOKEN");
                execute(conn, "ALTER TABLE CUSTOMER_ORDER ADD COLUMN PAYMENT_CONFIRMATION_TOKEN "
                        + "VARCHAR(64) NULL AFTER PAYMENT_INFO_ID_FK");
            }
            if ("NO".equals(nullable(conn, "PAYMENT_INFO_ID_FK"))) {
                log.info("Making CUSTOMER_ORDER.PAYMENT_INFO_ID_FK nullable");
                execute(conn, "ALTER TABLE CUSTOMER_ORDER MODIFY COLUMN PAYMENT_INFO_ID_FK BIGINT NULL");
            }
        }
    }

    /** Returns "YES"/"NO", or null when the column does not exist. */
    private static String nullable(Connection conn, String column) throws SQLException {
        try (PreparedStatement st = conn.prepareStatement(COLUMN_QUERY)) {
            st.setString(1, column);
            try (ResultSet rs = st.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private static void execute(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute(sql);
        }
    }
}
