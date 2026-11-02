package com.cse5234.inventorymanagement.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InventoryDataInitializerTest {

    /** The ITEM table exactly as "Lab 8 - Database Scripts.txt" creates it. */
    private static final String LAB_SCRIPT_TABLE = "CREATE TABLE ITEM (ID int auto_increment primary key, "
            + "PRODUCT_ID varchar(255), NAME varchar(255), DESCRIPTION varchar(255), AVAILABLE_QUANTITY int, UNIT_PRICE double)";

    private EmbeddedDatabase db;

    @AfterEach
    void tearDown() {
        db.shutdown();
    }

    private JdbcClient start(String... scripts) {
        EmbeddedDatabaseBuilder builder = new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2).generateUniqueName(true);
        for (String script : scripts) {
            builder.addScript(script);
        }
        db = builder.build();
        return JdbcClient.create(db);
    }

    @Test
    void labScriptTableGetsTheExtraColumnsAndFiveProducts() throws Exception {
        JdbcClient jdbc = start();
        jdbc.sql(LAB_SCRIPT_TABLE).update();

        new InventoryDataInitializer(db).initialize();

        assertEquals(5, jdbc.sql("SELECT COUNT(*) FROM ITEM").query(Long.class).single());
        assertEquals("placeholder2.png",
                jdbc.sql("SELECT IMAGE_URL FROM ITEM WHERE PRODUCT_ID = 'p2'").query(String.class).single());
        assertEquals("Audio",
                jdbc.sql("SELECT CATEGORY FROM ITEM WHERE PRODUCT_ID = 'p4'").query(String.class).single());
    }

    @Test
    void missingTableIsCreatedAndFilled() throws Exception {
        JdbcClient jdbc = start();

        new InventoryDataInitializer(db).initialize();

        assertEquals(5, jdbc.sql("SELECT COUNT(*) FROM ITEM").query(Long.class).single());
    }

    @Test
    void runningTwiceDoesNotDuplicateRows() throws Exception {
        JdbcClient jdbc = start("db/schema.sql");

        new InventoryDataInitializer(db).initialize();
        new InventoryDataInitializer(db).initialize();

        assertEquals(5, jdbc.sql("SELECT COUNT(*) FROM ITEM").query(Long.class).single());
    }

    @Test
    void existingRowsAreLeftAlone() throws Exception {
        JdbcClient jdbc = start("db/schema.sql");
        jdbc.sql("INSERT INTO ITEM (PRODUCT_ID, NAME, AVAILABLE_QUANTITY, UNIT_PRICE) VALUES ('p7', 'Webcam', 3, 59.0)")
                .update();

        new InventoryDataInitializer(db).initialize();

        assertEquals(1, jdbc.sql("SELECT COUNT(*) FROM ITEM").query(Long.class).single());
    }
}
