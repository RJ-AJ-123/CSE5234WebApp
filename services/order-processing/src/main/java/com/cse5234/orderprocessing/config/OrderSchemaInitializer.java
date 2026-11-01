package com.cse5234.orderprocessing.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Prepares the order tables when the service starts, so nobody has to connect to RDS by hand:
 * <ol>
 *   <li>runs db/order-schema.sql, which creates tables that do not exist yet,</li>
 *   <li>migrates tables created by the lab script: adds missing columns (e.g. PRODUCT_ID) and
 *       widens varchar columns that are too narrow (e.g. CVV varchar(3)); old columns and rows stay,</li>
 *   <li>fails startup if a column is still missing or too narrow, so the problem shows up at
 *       deploy time instead of as failed orders.</li>
 * </ol>
 * Safe to run on every cold start, including several Lambda instances starting at once: a failed
 * ALTER (e.g. another instance already added the column) is only logged, and the final check
 * reads the schema again. Set ORDER_INIT_SCHEMA=false to turn it off.
 */
@Component
@ConditionalOnProperty(name = "order.init-schema", havingValue = "true", matchIfMissing = true)
public class OrderSchemaInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(OrderSchemaInitializer.class);

    private static final Pattern VARCHAR = Pattern.compile("varchar\\((\\d+)\\)", Pattern.CASE_INSENSITIVE);

    /** Columns the service writes and their definitions; must match db/order-schema.sql. */
    static final Map<String, Map<String, String>> EXPECTED_COLUMNS = new LinkedHashMap<>();
    static {
        Map<String, String> shipping = new LinkedHashMap<>();
        for (String column : List.of("ADDRESS1", "ADDRESS2", "CITY", "STATE", "COUNTRY", "POSTAL_CODE", "EMAIL")) {
            shipping.put(column, "varchar(255)");
        }
        EXPECTED_COLUMNS.put("SHIPPING_INFO", shipping);

        Map<String, String> payment = new LinkedHashMap<>();
        payment.put("HOLDER_NAME", "varchar(255)");
        payment.put("CARD_NUM", "varchar(255)");
        payment.put("EXP_DATE", "varchar(255)");
        payment.put("CVV", "varchar(4)");
        EXPECTED_COLUMNS.put("PAYMENT_INFO", payment);

        Map<String, String> order = new LinkedHashMap<>();
        order.put("CUSTOMER_NAME", "varchar(255)");
        order.put("CUSTOMER_EMAIL", "varchar(255)");
        order.put("SHIPPING_INFO_ID_FK", "int");
        order.put("PAYMENT_INFO_ID_FK", "int");
        order.put("STATUS", "varchar(255) default 'New'");
        EXPECTED_COLUMNS.put("CUSTOMER_ORDER", order);

        Map<String, String> lineItem = new LinkedHashMap<>();
        lineItem.put("PRODUCT_ID", "varchar(255)");
        lineItem.put("ITEM_NAME", "varchar(255)");
        lineItem.put("QUANTITY", "int");
        lineItem.put("CUSTOMER_ORDER_ID_FK", "int");
        EXPECTED_COLUMNS.put("CUSTOMER_ORDER_LINE_ITEM", lineItem);
    }

    private final DataSource dataSource;

    public OrderSchemaInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) throws SQLException {
        initialize();
    }

    /** Creates and migrates the order tables; returns the changes made to existing tables. */
    public List<String> initialize() throws SQLException {
        List<String> changes = new ArrayList<>();
        List<String> ddlErrors = new ArrayList<>();
        try (Connection conn = dataSource.getConnection()) {
            log.info("Connected to database '{}'; creating missing order tables", conn.getCatalog());
            new ResourceDatabasePopulator(new ClassPathResource("db/order-schema.sql")).populate(conn);

            for (Map.Entry<String, Map<String, String>> table : EXPECTED_COLUMNS.entrySet()) {
                migrate(conn, table.getKey(), table.getValue(), changes, ddlErrors);
            }
            verify(conn, ddlErrors);
        }
        changes.forEach(change -> log.info("Migrated order schema: {}", change));
        log.info("Order tables are ready");
        return changes;
    }

    /** Adds missing columns and widens narrow varchar columns of one existing table. */
    private static void migrate(Connection conn, String table, Map<String, String> expected,
                                List<String> changes, List<String> ddlErrors) throws SQLException {
        Map<String, Integer> actual = columnSizes(conn, table);
        for (Map.Entry<String, String> column : expected.entrySet()) {
            String name = column.getKey();
            String definition = column.getValue();
            if (!actual.containsKey(name)) {
                apply(conn, "ALTER TABLE " + table + " ADD COLUMN " + name + " " + definition,
                        table + "." + name + " added", changes, ddlErrors);
                continue;
            }
            Integer required = requiredLength(definition);
            if (required != null && actual.get(name) < required) {
                apply(conn, "ALTER TABLE " + table + " MODIFY COLUMN " + name + " " + definition,
                        table + "." + name + " widened to varchar(" + required + ")", changes, ddlErrors);
            }
        }
    }

    /**
     * Runs one ALTER. A failure is not fatal here: another instance may have made the same change
     * between our read and this ALTER. verify() reads the schema again and decides.
     */
    private static void apply(Connection conn, String sql, String change,
                              List<String> changes, List<String> ddlErrors) {
        try {
            execute(conn, sql);
            changes.add(change);
        } catch (SQLException exception) {
            log.warn("'{}' failed ({}); checking the schema again", sql, exception.getMessage());
            ddlErrors.add(sql + ": " + exception.getMessage());
        }
    }

    /** Throws if any table still lacks a column the service writes, or has one that is too narrow. */
    static void verify(Connection conn, List<String> ddlErrors) throws SQLException {
        Map<String, List<String>> problems = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, String>> table : EXPECTED_COLUMNS.entrySet()) {
            Map<String, Integer> actual = columnSizes(conn, table.getKey());
            List<String> tableProblems = new ArrayList<>();
            for (Map.Entry<String, String> column : table.getValue().entrySet()) {
                Integer size = actual.get(column.getKey());
                Integer required = requiredLength(column.getValue());
                if (size == null) {
                    tableProblems.add(column.getKey() + " missing");
                } else if (required != null && size < required) {
                    tableProblems.add(column.getKey() + " narrower than varchar(" + required + ")");
                }
            }
            if (!tableProblems.isEmpty()) {
                problems.put(table.getKey(), tableProblems);
            }
        }
        if (!problems.isEmpty()) {
            throw new IllegalStateException("Order tables do not match db/order-schema.sql: " + problems
                    + (ddlErrors.isEmpty() ? "" : "; failed changes: " + ddlErrors));
        }
    }

    /** Length of a varchar definition, or null for other types. */
    private static Integer requiredLength(String definition) {
        Matcher varchar = VARCHAR.matcher(definition);
        return varchar.find() ? Integer.valueOf(varchar.group(1)) : null;
    }

    /** Upper-case column name to its declared size (length for varchar columns). */
    private static Map<String, Integer> columnSizes(Connection conn, String table) throws SQLException {
        Map<String, Integer> sizes = new LinkedHashMap<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM " + table + " WHERE 1 = 0")) {
            var meta = rs.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                sizes.put(meta.getColumnName(i).toUpperCase(), meta.getPrecision(i));
            }
        }
        return sizes;
    }

    private static void execute(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute(sql);
        }
    }
}
