package com.cse5234.payment.dto;

import java.math.BigDecimal;

/**
 * Card payment posted by the order-processing service. The card number and CVV are only
 * used for validation and are never persisted in full.
 */
public record PaymentRequest(
        String cardNumber,
        String expirationDate,
        String cvvCode,
        String cardHolderName,
        BigDecimal amount
) {
    @Override
    public String toString() {
        return "PaymentRequest[redacted]";
    }
}
