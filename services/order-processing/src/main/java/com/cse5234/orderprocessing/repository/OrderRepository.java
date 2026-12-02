package com.cse5234.orderprocessing.repository;

import com.cse5234.orderprocessing.dto.OrderRequest.ShippingRequest;
import com.cse5234.orderprocessing.mapper.OrderMapper;
import com.cse5234.orderprocessing.mapper.OrderMapper.GeneratedId;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Saves validated, paid orders to the storefront's order tables. */
@Repository
public class OrderRepository {

    /** One line of a saved order; the item name comes from inventory, not from the client. */
    public record OrderLine(String productId, String itemName, int quantity) {
    }

    private final OrderMapper mapper;

    public OrderRepository(OrderMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Inserts SHIPPING_INFO, CUSTOMER_ORDER and one CUSTOMER_ORDER_LINE_ITEM per line in one
     * transaction, so a failure leaves no partial order. Returns the new CUSTOMER_ORDER.ID.
     *
     * <p>Lab 9: no card details are stored with the order. CUSTOMER_ORDER keeps only the
     * confirmation token returned by the independent payment service.
     */
    @Transactional
    public long save(ShippingRequest shipping, String paymentToken, List<OrderLine> lines) {
        GeneratedId shippingId = new GeneratedId();
        mapper.insertShipping(shipping, shippingId);

        // Checkout has already deducted stock in this transaction. The batch job must skip it.
        GeneratedId orderId = new GeneratedId();
        mapper.insertOrder(shipping.name(), shippingId.getId(), paymentToken, orderId);

        for (OrderLine line : lines) {
            mapper.insertLine(orderId.getId(), line);
        }
        return orderId.getId();
    }
}
