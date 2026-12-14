package com.cse5234.orderprocessing.repository;

import com.cse5234.orderprocessing.dto.OrderRequest.ShippingRequest;
import com.cse5234.orderprocessing.mapper.OrderMapper;
import com.cse5234.orderprocessing.mapper.OrderMapper.GeneratedId;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Saves validated, paid orders to the storefront's order tables. */
@Repository
public class OrderRepository {

    /**
     * One line of a saved order. The item name and unit price are snapshots from inventory, not
     * from the client, so later catalog price changes do not alter what this order cost.
     */
    public record OrderLine(String productId, String itemName, int quantity,
                            BigDecimal unitPrice, BigDecimal lineTotal) {

        /** Builds a line from the catalog unit price; both amounts are rounded to cents. */
        public static OrderLine priced(String productId, String itemName, int quantity, BigDecimal unitPrice) {
            BigDecimal price = unitPrice.setScale(2, RoundingMode.HALF_UP);
            return new OrderLine(productId, itemName, quantity, price,
                    price.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP));
        }
    }

    /** The confirmation number is derived from CUSTOMER_ORDER.ID, e.g. 42 becomes CONF-000042. */
    public static String confirmationNumber(long orderId) {
        return String.format("CONF-%06d", orderId);
    }

    private final OrderMapper mapper;

    public OrderRepository(OrderMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Inserts SHIPPING_INFO, CUSTOMER_ORDER (with its total and confirmation number) and one
     * CUSTOMER_ORDER_LINE_ITEM per line (with unit price and line total) in one transaction, so a
     * failure leaves no partial order. Returns the new CUSTOMER_ORDER.ID.
     *
     * <p>Lab 9: no card details are stored with the order. CUSTOMER_ORDER keeps only the
     * confirmation token returned by the independent payment service.
     */
    @Transactional
    public long save(ShippingRequest shipping, String paymentToken, List<OrderLine> lines, BigDecimal total) {
        GeneratedId shippingId = new GeneratedId();
        mapper.insertShipping(shipping, shippingId);

        // Checkout has already deducted stock in this transaction. The batch job must skip it.
        GeneratedId orderId = new GeneratedId();
        String email = shipping.email() == null || shipping.email().isBlank() ? null : shipping.email().trim();
        mapper.insertOrder(shipping.name(), email, shippingId.getId(), paymentToken, total, orderId);
        // The number comes from the generated ID, so it is written in the same transaction.
        mapper.setConfirmationNumber(orderId.getId(), confirmationNumber(orderId.getId()));

        for (OrderLine line : lines) {
            mapper.insertLine(orderId.getId(), line);
        }
        return orderId.getId();
    }
}
