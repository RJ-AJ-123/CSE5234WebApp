package com.cse5234.inventorymanagement.config;

import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lets DB_URL leave out the database name, e.g. {@code jdbc:mysql://<endpoint>:3306/}.
 * Before the connection pool starts, it connects to the server, finds the database that holds
 * the ITEM table, adds that name to the URL and logs it. A URL that already names a database is
 * used as is.
 */
@Component
public class DatabaseNameResolver implements BeanPostProcessor {

    private static final Logger log = LoggerFactory.getLogger(DatabaseNameResolver.class);

    /** jdbc:mysql://host[:port] [/database] [?params] */
    private static final Pattern MYSQL_URL = Pattern.compile("^(jdbc:mysql://[^/?]+)/?([^?]*)(\\?.*)?$");

    private static final Set<String> SYSTEM_SCHEMAS =
            Set.of("information_schema", "mysql", "performance_schema", "sys");

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (bean instanceof HikariDataSource ds) {
            String url = ds.getJdbcUrl();
            Matcher m = url == null ? null : MYSQL_URL.matcher(url);
            if (m != null && m.matches() && m.group(2).isBlank()) {
                try (Connection conn = DriverManager.getConnection(url, ds.getUsername(), ds.getPassword())) {
                    String database = findDatabase(conn);
                    log.info("DB_URL has no database name; using database '{}'", database);
                    ds.setJdbcUrl(m.group(1) + "/" + database + (m.group(3) == null ? "" : m.group(3)));
                } catch (SQLException e) {
                    throw new IllegalStateException("Could not look up the database name: " + e.getMessage(), e);
                }
            }
        }
        return bean;
    }

    /**
     * Picks the database that has an ITEM table. If none has one yet and there is exactly one
     * non-system database, picks that (the startup initializer then creates ITEM in it).
     */
    static String findDatabase(Connection conn) throws SQLException {
        List<String> withItem = new ArrayList<>();
        List<String> userSchemas = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT SCHEMA_NAME FROM information_schema.SCHEMATA")) {
            while (rs.next()) {
                String schema = rs.getString(1);
                if (!SYSTEM_SCHEMAS.contains(schema.toLowerCase(Locale.ROOT))) {
                    userSchemas.add(schema);
                }
            }
        }
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT DISTINCT TABLE_SCHEMA FROM information_schema.TABLES WHERE UPPER(TABLE_NAME) = 'ITEM'")) {
            while (rs.next()) {
                String schema = rs.getString(1);
                if (!SYSTEM_SCHEMAS.contains(schema.toLowerCase(Locale.ROOT))) {
                    withItem.add(schema);
                }
            }
        }
        log.info("Databases on the server: {}; with an ITEM table: {}", userSchemas, withItem);

        if (withItem.size() == 1) {
            return withItem.get(0);
        }
        if (withItem.isEmpty() && userSchemas.size() == 1) {
            return userSchemas.get(0);
        }
        throw new IllegalStateException("Cannot choose a database automatically (databases: " + userSchemas
                + ", with ITEM: " + withItem + "). Add the database name to the end of DB_URL.");
    }
}
