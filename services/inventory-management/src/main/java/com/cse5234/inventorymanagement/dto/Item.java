package com.cse5234.inventorymanagement.dto;

public record Item(String id, String name, double price, int availableQuantity, String imageUrl,
                   String categoryId, String category, String description) {
}
