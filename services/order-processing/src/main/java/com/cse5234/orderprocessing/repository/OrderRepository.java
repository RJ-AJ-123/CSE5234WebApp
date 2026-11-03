package com.cse5234.orderprocessing.repository;

import com.cse5234.orderprocessing.dto.OrderRequest.PaymentRequest;
import com.cse5234.orderprocessing.dto.OrderRequest.ShippingRequest;
import com.cse5234.orderprocessing.mapper.OrderMapper;
import com.cse5234.orderprocessing.mapper.OrderMapper.GeneratedId;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Saves orders to the pre-provisioned Lab 8 order tables. */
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
     * Inserts SHIPPING_INFO, PAYMENT_INFO, CUSTOMER_ORDER and one CUSTOMER_ORDER_LINE_ITEM per line
     * in one transaction, so a failure leaves no partial order. Returns the new CUSTOMER_ORDER.ID.
     * Payment details are not stored in full: CARD_NUM keeps only the last four digits and CVV
     * stays NULL, because CVVs must not be kept after a transaction.
     */
    @Transactional
    public long save(ShippingRequest shipping, PaymentRequest payment, List<OrderLine> lines) {
        GeneratedId shippingId = new GeneratedId();
        mapper.insertShipping(shipping, shippingId);

        GeneratedId paymentId = new GeneratedId();
        mapper.insertPayment(payment.cardHolderName(), maskCardNumber(payment.cardNumber()),
                payment.expirationDate(), paymentId);

        // STATUS is left to its column default ('New'); the form has no email yet.
        GeneratedId orderId = new GeneratedId();
        mapper.insertOrder(shipping.name(), shippingId.getId(), paymentId.getId(), orderId);

        for (OrderLine line : lines) {
            mapper.insertLine(orderId.getId(), line);
        }
        return orderId.getId();
    }

    /** Keeps the last four digits, e.g. "4111 1111 1111 1111" becomes "************1111". */
    static String maskCardNumber(String cardNumber) {
        String digits = cardNumber.replaceAll("\\D", "");
        if (digits.length() <= 4) {
            return "*".repeat(digits.length());
        }
        return "*".repeat(digits.length() - 4) + digits.substring(digits.length() - 4);
    }

}
