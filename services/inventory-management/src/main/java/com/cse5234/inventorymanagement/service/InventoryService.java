package com.cse5234.inventorymanagement.service;

import com.cse5234.inventorymanagement.dto.Item;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Reads warehouse inventory from the ITEM table in RDS (Lab 8).
 * The API id is the PRODUCT_ID column (p1, p2, ...), matched case-insensitively.
 */
@Service
public class InventoryService {

    private static final String SELECT = """
            SELECT PRODUCT_ID, NAME, DESCRIPTION, AVAILABLE_QUANTITY, UNIT_PRICE,
                   IMAGE_URL, CATEGORY_ID, CATEGORY
            FROM ITEM
            """;

    private static final RowMapper<Item> ITEM_MAPPER = (rs, rowNum) -> new Item(
            rs.getString("PRODUCT_ID"),
            rs.getString("NAME"),
            rs.getDouble("UNIT_PRICE"),
            rs.getInt("AVAILABLE_QUANTITY"),
            rs.getString("IMAGE_URL"),
            rs.getString("CATEGORY_ID"),
            rs.getString("CATEGORY"),
            rs.getString("DESCRIPTION"));

    private final JdbcClient jdbc;

    public InventoryService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Item> findAll() {
        return jdbc.sql(SELECT + " ORDER BY ID").query(ITEM_MAPPER).list();
    }

    public Optional<Item> findById(String id) {
        return jdbc.sql(SELECT + " WHERE LOWER(PRODUCT_ID) = ?")
                .param(id.trim().toLowerCase(Locale.ROOT))
                .query(ITEM_MAPPER)
                .optional();
    }

    /** Case-insensitive partial match on item name. */
    public List<Item> findByName(String name) {
        String needle = name.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return jdbc.sql(SELECT + " WHERE LOWER(NAME) LIKE ? ESCAPE '\\' ORDER BY ID")
                .param("%" + needle + "%")
                .query(ITEM_MAPPER)
                .list();
    }
}
