package com.cse5234.payment.dto;

/** The confirmation token the caller stores instead of card details. */
public record PaymentResponse(String confirmationToken) {
}
