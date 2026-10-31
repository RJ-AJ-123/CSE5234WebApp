package com.cse5234.inventorymanagement.service;

import com.cse5234.inventorymanagement.dto.Item;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads warehouse inventory from the ITEM table in RDS (Lab 8).
 * The API id is "p" + ITEM_NUMBER, so p2 maps to the row with ITEM_NUMBER 2.
 */
@Service
public class InventoryService {

    private static final String SELECT = """
            SELECT ITEM_NUMBER, NAME, DESCRIPTION, AVAILABLE_QUANTITY, UNIT_PRICE,
                   IMAGE_URL, CATEGORY_ID, CATEGORY
            FROM ITEM
            """;

    private static final Pattern API_ID = Pattern.compile("[pP](\\d{1,9})");

    private static final RowMapper<Item> ITEM_MAPPER = (rs, rowNum) -> new Item(
            "p" + rs.getInt("ITEM_NUMBER"),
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
        return jdbc.sql(SELECT + " ORDER BY ITEM_NUMBER").query(ITEM_MAPPER).list();
    }

    public Optional<Item> findById(String id) {
        Matcher m = API_ID.matcher(id.trim());
        if (!m.matches()) {
            return Optional.empty();
        }
        return jdbc.sql(SELECT + " WHERE ITEM_NUMBER = ?")
                .param(Integer.parseInt(m.group(1)))
                .query(ITEM_MAPPER)
                .optional();
    }

    /** Case-insensitive partial match on item name. */
    public List<Item> findByName(String name) {
        String needle = name.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return jdbc.sql(SELECT + " WHERE LOWER(NAME) LIKE ? ESCAPE '\\' ORDER BY ITEM_NUMBER")
                .param("%" + needle + "%")
                .query(ITEM_MAPPER)
                .list();
    }
}
