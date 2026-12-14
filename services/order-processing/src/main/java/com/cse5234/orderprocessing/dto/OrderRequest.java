package com.cse5234.orderprocessing.dto;

import java.util.List;

/** JSON request combining the frontend cart, payment, and shipping data. */
public record OrderRequest(
        List<OrderItemRequest> items,
        PaymentRequest payment,
        ShippingRequest shipping
) {

    /** Matches the frontend CartItem fields. */
    public record OrderItemRequest(
            String productId,
            Integer quantity
    ) {
    }

    /** Matches the frontend PaymentInfo fields. */
    public record PaymentRequest(
            String cardNumber,
            String expirationDate,
            String cvvCode,
            String cardHolderName
    ) {
        @Override
        public String toString() {
            return "PaymentRequest[redacted]";
        }
    }

    /**
     * Matches the frontend ShippingInfo fields; addressLine2 is optional. email is the customer's
     * contact address, saved as CUSTOMER_ORDER.CUSTOMER_EMAIL; it is optional so older clients that
     * do not send it still work, but it must be a valid address when present.
     */
    public record ShippingRequest(
            String name,
            String addressLine1,
            String addressLine2,
            String city,
            String state,
            String zip,
            String email
    ) {
    }
}
