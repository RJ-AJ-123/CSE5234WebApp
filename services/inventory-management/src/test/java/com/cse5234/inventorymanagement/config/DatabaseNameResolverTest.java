package com.cse5234.inventorymanagement.config;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseNameResolverTest {

    private Connection conn;

    @BeforeEach
    void setUp() throws Exception {
        conn = DriverManager.getConnection("jdbc:h2:mem:resolver" + System.nanoTime());
    }

    @AfterEach
    void tearDown() throws Exception {
        conn.close();
    }

    private void exec(String sql) throws Exception {
        try (Statement st = conn.createStatement()) {
            st.execute(sql);
        }
    }

    @Test
    void picksTheSchemaThatHoldsItem() throws Exception {
        exec("CREATE SCHEMA SHOP");
        exec("CREATE SCHEMA OTHER");
        exec("CREATE TABLE SHOP.ITEM (ID int)");

        assertEquals("SHOP", DatabaseNameResolver.findDatabase(conn));
    }

    @Test
    void picksTheOnlyUserSchemaWhenNoItemTableExistsYet() throws Exception {
        // A fresh H2 database has a single user schema, PUBLIC, and no ITEM table.
        assertEquals("PUBLIC", DatabaseNameResolver.findDatabase(conn));
    }

    @Test
    void refusesToGuessBetweenSeveralSchemas() throws Exception {
        exec("CREATE SCHEMA A");
        exec("CREATE SCHEMA B");

        assertThrows(IllegalStateException.class, () -> DatabaseNameResolver.findDatabase(conn));
    }

    @Test
    void urlThatAlreadyNamesADatabaseIsLeftAlone() {
        try (HikariDataSource ds = new HikariDataSource()) {
            ds.setJdbcUrl("jdbc:mysql://example.invalid:3306/shop?useSSL=true");
            new DatabaseNameResolver().postProcessAfterInitialization(ds, "dataSource");
            assertEquals("jdbc:mysql://example.invalid:3306/shop?useSSL=true", ds.getJdbcUrl());
        }
    }
}
