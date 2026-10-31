package com.cse5234.inventorymanagement.config;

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
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Prepares the ITEM table when the service starts, so nobody has to connect to RDS by hand:
 * <ol>
 *   <li>creates ITEM if it does not exist,</li>
 *   <li>adds IMAGE_URL, CATEGORY_ID and CATEGORY if the table was created with the lab script,</li>
 *   <li>inserts the 5 products from db/data.sql if the table is empty.</li>
 * </ol>
 * Each step is skipped when it is already done, so it is safe to run on every cold start.
 * Set INVENTORY_INIT_DATA=false to turn it off.
 */
@Component
@ConditionalOnProperty(name = "inventory.init-data", havingValue = "true", matchIfMissing = true)
public class InventoryDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(InventoryDataInitializer.class);

    private static final String TABLE = "ITEM";

    private static final Map<String, String> EXTRA_COLUMNS = new LinkedHashMap<>();
    static {
        EXTRA_COLUMNS.put("IMAGE_URL", "varchar(255)");
        EXTRA_COLUMNS.put("CATEGORY_ID", "varchar(255)");
        EXTRA_COLUMNS.put("CATEGORY", "varchar(255)");
    }

    private final DataSource dataSource;

    public InventoryDataInitializer(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) throws SQLException {
        initialize();
    }

    public void initialize() throws SQLException {
        try (Connection conn = dataSource.getConnection()) {
            log.info("Connected to database '{}'", conn.getCatalog());
            if (tableExists(conn)) {
                logTable(conn);
            } else {
                log.info("Table {} not found; creating it from db/schema.sql", TABLE);
                new ResourceDatabasePopulator(new ClassPathResource("db/schema.sql")).populate(conn);
            }

            for (Map.Entry<String, String> column : EXTRA_COLUMNS.entrySet()) {
                if (!columnExists(conn, column.getKey())) {
                    log.info("Adding column {}.{}", TABLE, column.getKey());
                    try (Statement st = conn.createStatement()) {
                        st.execute("ALTER TABLE " + TABLE + " ADD COLUMN " + column.getKey() + " " + column.getValue());
                    }
                }
            }

            if (rowCount(conn) == 0) {
                log.info("Table {} is empty; inserting products from db/data.sql", TABLE);
                new ResourceDatabasePopulator(new ClassPathResource("db/data.sql")).populate(conn);
            } else {
                log.info("Table {} already has data; leaving rows unchanged", TABLE);
            }
        }
    }

    /** Logs the ITEM columns, to compare with what the service expects. */
    private static void logTable(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM " + TABLE + " WHERE 1 = 0")) {
            var meta = rs.getMetaData();
            StringBuilder cols = new StringBuilder();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                cols.append(i > 1 ? ", " : "").append(meta.getColumnName(i));
            }
            log.info("Existing {} columns: [{}]", TABLE, cols);
        }
    }

    private static boolean tableExists(Connection conn) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        for (String name : new String[] {TABLE, TABLE.toLowerCase()}) {
            try (ResultSet rs = meta.getTables(conn.getCatalog(), null, name, new String[] {"TABLE"})) {
                if (rs.next()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean columnExists(Connection conn, String column) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM " + TABLE + " WHERE 1 = 0")) {
            var meta = rs.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                if (meta.getColumnName(i).equalsIgnoreCase(column)) {
                    return true;
                }
            }
            return false;
        }
    }

    private static long rowCount(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + TABLE)) {
            rs.next();
            return rs.getLong(1);
        }
    }
}
