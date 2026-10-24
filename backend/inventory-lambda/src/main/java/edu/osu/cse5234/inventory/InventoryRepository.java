package edu.osu.cse5234.inventory;

import java.util.List;
import java.util.Optional;

/** Hard-coded warehouse inventory (allowed by the Lab 7 spec). */
public final class InventoryRepository {

    private static final List<Item> ITEMS = List.of(
            new Item("p1", "Wireless Mouse", 24.99, 50, "placeholder1.png"),
            new Item("p2", "Mechanical Keyboard", 89.99, 20, "placeholder2.png"),
            new Item("p3", "USB-C Hub", 34.50, 35, "placeholder3.png"),
            new Item("p4", "Noise-Cancelling Headphones", 149.00, 10, "placeholder4.png"),
            new Item("p5", "Laptop Stand", 39.95, 25, "placeholder5.png"));

    private InventoryRepository() {
    }

    public static List<Item> findAll() {
        return ITEMS;
    }

    public static Optional<Item> findById(String id) {
        return ITEMS.stream().filter(i -> i.id().equalsIgnoreCase(id)).findFirst();
    }

    /** Case-insensitive partial match on item name. */
    public static List<Item> findByName(String name) {
        String needle = name.toLowerCase();
        return ITEMS.stream().filter(i -> i.name().toLowerCase().contains(needle)).toList();
    }
}
