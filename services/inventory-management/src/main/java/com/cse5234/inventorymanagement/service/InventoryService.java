package com.cse5234.inventorymanagement.service;

import com.cse5234.inventorymanagement.dto.Item;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Hard-coded warehouse inventory (allowed by the Lab 7 spec). */
@Service
public class InventoryService {

    private static final List<Item> ITEMS = List.of(
            new Item("p1", "Wireless Mouse", 24.99, 50, "placeholder1.png", "input-devices", "Input Devices",
                    "A compact mouse that connects over a 2.4 GHz USB receiver, with a quiet click and a smooth "
                            + "optical sensor. It runs for months on a single AA battery."),
            new Item("p2", "Mechanical Keyboard", 89.99, 20, "placeholder2.png", "input-devices", "Input Devices",
                    "A full-size keyboard with tactile mechanical switches and white backlighting. Its solid build "
                            + "and detachable USB-C cable make it ready for long typing sessions."),
            new Item("p3", "USB-C Hub", 34.50, 35, "placeholder3.png", "accessories", "Accessories",
                    "Turns one USB-C port into HDMI, two USB-A ports, an SD card reader and pass-through charging. "
                            + "Its slim aluminum body fits easily in a laptop bag."),
            new Item("p4", "Noise-Cancelling Headphones", 149.00, 10, "placeholder4.png", "audio", "Audio",
                    "Over-ear headphones with active noise cancelling that quiets trains, offices and airplanes. "
                            + "Up to 30 hours of battery life and soft cushions for all-day comfort."),
            new Item("p5", "Laptop Stand", 39.95, 25, "placeholder5.png", "accessories", "Accessories",
                    "An adjustable aluminum stand that raises your laptop to eye level for better posture. It folds "
                            + "flat for travel, and its open design keeps your laptop cool."));

    public List<Item> findAll() {
        return ITEMS;
    }

    public Optional<Item> findById(String id) {
        return ITEMS.stream().filter(i -> i.id().equalsIgnoreCase(id)).findFirst();
    }

    /** Case-insensitive partial match on item name. */
    public List<Item> findByName(String name) {
        String needle = name.toLowerCase(Locale.ROOT);
        return ITEMS.stream().filter(i -> i.name().toLowerCase(Locale.ROOT).contains(needle)).toList();
    }
}
