package com.cse5234.batch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * Processes {@code New} orders: reduces {@code ITEM.AVAILABLE_QUANTITY} by each order's quantities
 * and sets the order to {@code Processed}.
 *
 * <p>Each order is handled in its own transaction, so one bad order does not block the others.
 * The order row is locked and re-checked first, so overlapping runs never process an order twice.
 * An order that cannot be fulfilled (not enough stock, unknown product, no line items) is rolled
 * back, logged and left {@code New}; the next run tries it again.
 */
final class OrderBatchProcessor {

    static final String NEW = "New";
    static final String PROCESSED = "Processed";

    /** Totals of one run. */
    record Summary(int found, int processed, int skipped, int failed) {
        Map<String, Object> toMap() {
            return Map.of("found", found, "processed", processed, "skipped", skipped, "failed", failed);
        }
    }

    private enum Outcome { PROCESSED, SKIPPED, ALREADY_DONE }

    private final Connection connection;
    private final Consumer<String> log;
    private final int batchSize;

    OrderBatchProcessor(Connection connection, Consumer<String> log, int batchSize) {
        this.connection = connection;
        this.log = log;
        this.batchSize = batchSize;
    }

    Summary run() throws SQLException {
        connection.setAutoCommit(true);
        List<Long> orderIds = findNewOrderIds();
        log.accept("Found " + orderIds.size() + " New order(s)");

        connection.setAutoCommit(false);
        int processed = 0;
        int skipped = 0;
        int failed = 0;
        for (long orderId : orderIds) {
            try {
                Outcome outcome = processOrder(orderId);
                if (outcome == Outcome.PROCESSED) {
                    connection.commit();
                    processed++;
                } else {
                    connection.rollback();
                    if (outcome == Outcome.SKIPPED) {
                        skipped++;
                    }
                }
            } catch (SQLException e) {
                connection.rollback();
                failed++;
                log.accept("Order " + orderId + ": failed, rolled back: " + e.getMessage());
            }
        }
        return new Summary(orderIds.size(), processed, skipped, failed);
    }

    private List<Long> findNewOrderIds() throws SQLException {
        List<Long> ids = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT ID FROM CUSTOMER_ORDER WHERE STATUS = ? ORDER BY ID LIMIT ?")) {
            statement.setString(1, NEW);
            statement.setInt(2, batchSize);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    ids.add(rows.getLong(1));
                }
            }
        }
        return ids;
    }

    private Outcome processOrder(long orderId) throws SQLException {
        // Lock the order and make sure no other run processed it in the meantime.
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT STATUS FROM CUSTOMER_ORDER WHERE ID = ? FOR UPDATE")) {
            statement.setLong(1, orderId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next() || !NEW.equals(rows.getString(1))) {
                    return Outcome.ALREADY_DONE;
                }
            }
        }

        // Quantity per product. Every line is validated on its own (summing in SQL would hide a
        // NULL or negative line behind valid ones). A TreeMap locks ITEM rows in a fixed order,
        // avoiding deadlocks.
        Map<String, Integer> quantities = new TreeMap<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT ID, PRODUCT_ID, QUANTITY FROM CUSTOMER_ORDER_LINE_ITEM WHERE CUSTOMER_ORDER_ID_FK = ?")) {
            statement.setLong(1, orderId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    long lineId = rows.getLong(1);
                    String productId = rows.getString(2);
                    if (productId == null || productId.isBlank()) {
                        return skip(orderId, "line " + lineId + " has no product ID");
                    }
                    long quantity = rows.getLong(3);
                    if (rows.wasNull() || quantity <= 0) {
                        return skip(orderId, "line " + lineId + " has an invalid quantity ("
                                + (rows.wasNull() ? "NULL" : quantity) + ")");
                    }
                    long total = quantities.getOrDefault(productId, 0) + quantity;
                    if (total > Integer.MAX_VALUE) {
                        return skip(orderId, "quantity for " + productId + " is too large");
                    }
                    quantities.put(productId, (int) total);
                }
            }
        }
        if (quantities.isEmpty()) {
            return skip(orderId, "no line items");
        }

        // Lock each item and check that there is enough stock for the whole order.
        for (Map.Entry<String, Integer> line : quantities.entrySet()) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT AVAILABLE_QUANTITY FROM ITEM WHERE PRODUCT_ID = ? FOR UPDATE")) {
                statement.setString(1, line.getKey());
                try (ResultSet rows = statement.executeQuery()) {
                    if (!rows.next()) {
                        return skip(orderId, "unknown product " + line.getKey());
                    }
                    int available = rows.getInt(1);
                    if (rows.wasNull()) {
                        return skip(orderId, "product " + line.getKey() + " has no available quantity");
                    }
                    if (available < line.getValue()) {
                        return skip(orderId, "not enough stock for " + line.getKey()
                                + " (needs " + line.getValue() + ", has " + available + ")");
                    }
                }
            }
        }

        StringBuilder reduced = new StringBuilder();
        for (Map.Entry<String, Integer> line : quantities.entrySet()) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE ITEM SET AVAILABLE_QUANTITY = AVAILABLE_QUANTITY - ? WHERE PRODUCT_ID = ?")) {
                statement.setInt(1, line.getValue());
                statement.setString(2, line.getKey());
                statement.executeUpdate();
            }
            reduced.append(reduced.isEmpty() ? "" : ", ").append(line.getKey()).append(" -").append(line.getValue());
        }
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE CUSTOMER_ORDER SET STATUS = ? WHERE ID = ? AND STATUS = ?")) {
            statement.setString(1, PROCESSED);
            statement.setLong(2, orderId);
            statement.setString(3, NEW);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("status of order " + orderId + " changed during processing");
            }
        }
        log.accept("Order " + orderId + ": Processed (" + reduced + ")");
        return Outcome.PROCESSED;
    }

    private Outcome skip(long orderId, String reason) {
        log.accept("Order " + orderId + ": skipped, left New: " + reason);
        return Outcome.SKIPPED;
    }
}
