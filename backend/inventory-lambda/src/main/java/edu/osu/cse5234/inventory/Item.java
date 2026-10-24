package edu.osu.cse5234.inventory;

public record Item(String id, String name, double price, int availableQuantity, String imageUrl) {
}
