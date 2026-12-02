package com.cse5234.orderprocessing.service;

/** A concurrent purchase consumed stock after the initial inventory API check. */
public class StockShortageException extends RuntimeException {
    private final String productId;
    private final int availableQuantity;

    public StockShortageException(String productId, int availableQuantity) {
        super("Insufficient stock for " + productId);
        this.productId = productId;
        this.availableQuantity = availableQuantity;
    }

    public String productId() {
        return productId;
    }

    public int availableQuantity() {
        return availableQuantity;
    }
}
