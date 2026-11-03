package com.cse5234.inventorymanagement.service;

import com.cse5234.inventorymanagement.dto.Item;
import com.cse5234.inventorymanagement.mapper.InventoryMapper;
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

    private final InventoryMapper mapper;

    public InventoryService(InventoryMapper mapper) {
        this.mapper = mapper;
    }

    public List<Item> findAll() {
        return mapper.findAll();
    }

    public Optional<Item> findById(String id) {
        return mapper.findById(id.trim().toLowerCase(Locale.ROOT));
    }

    /** Case-insensitive partial match on item name. */
    public List<Item> findByName(String name) {
        String needle = name.toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return mapper.findByName("%" + needle + "%");
    }
}
