package com.cse5234.inventorymanagement.controller;

import com.cse5234.inventorymanagement.dto.Item;
import com.cse5234.inventorymanagement.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping(value = "/inventory-management/inventory", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin(origins = "*", allowedHeaders = "Content-Type",
        methods = {RequestMethod.GET, RequestMethod.OPTIONS})
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping({"", "/items"})
    public ResponseEntity<?> getItems(
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String name
    ) {
        if (id != null && !id.isBlank()) {
            return getItem(id);
        }
        if (name != null && !name.isBlank()) {
            List<Item> matches = inventoryService.findByName(name);
            if (matches.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No items match name: " + name));
            }
            return ResponseEntity.ok(matches);
        }
        return ResponseEntity.ok(inventoryService.findAll());
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<?> getItem(@PathVariable String id) {
        Optional<Item> item = inventoryService.findById(id);
        if (item.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Item not found: " + id));
        }
        return ResponseEntity.ok(item.get());
    }
}
