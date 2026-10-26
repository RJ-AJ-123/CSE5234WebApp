package com.cse5234.orderprocessing.dto;

import java.math.BigDecimal;
import java.util.List;

/** Successful order confirmation with product unit prices and the order total. */
public record OrderResponse(
        String confirmationNumber,
        List<OrderItemResponse> items,
        BigDecimal totalPrice
) {

    public record OrderItemResponse(
            String name,
            BigDecimal price
    ) {
    }
}
