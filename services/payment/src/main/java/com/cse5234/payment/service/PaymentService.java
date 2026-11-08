package com.cse5234.payment.service;

import com.cse5234.payment.dto.PaymentRequest;
import com.cse5234.payment.mapper.PaymentMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.regex.Pattern;

/** Validates a card payment, records it, and returns a confirmation token. */
@Service
public class PaymentService {

    private static final Pattern CARD_DIGITS = Pattern.compile("\\d{12,19}");
    private static final Pattern CVV = Pattern.compile("\\d{3,4}");

    private final PaymentMapper mapper;

    public PaymentService(PaymentMapper mapper) {
        this.mapper = mapper;
    }

    public String process(PaymentRequest payment) {
        validate(payment);
        String token = "PAY-" + UUID.randomUUID();
        mapper.insertPayment(token, payment.cardHolderName().trim(),
                maskCardNumber(payment.cardNumber()), payment.expirationDate().trim(), payment.amount());
        return token;
    }

    private void validate(PaymentRequest payment) {
        if (payment == null || isBlank(payment.cardNumber()) || isBlank(payment.expirationDate())
                || isBlank(payment.cvvCode()) || isBlank(payment.cardHolderName())) {
            throw badRequest("cardNumber, expirationDate, cvvCode and cardHolderName are required.");
        }
        if (!CARD_DIGITS.matcher(digitsOf(payment.cardNumber())).matches()) {
            throw badRequest("cardNumber must contain 12 to 19 digits.");
        }
        if (!CVV.matcher(payment.cvvCode().trim()).matches()) {
            throw badRequest("cvvCode must be 3 or 4 digits.");
        }
        if (payment.amount() != null && payment.amount().compareTo(BigDecimal.ZERO) < 0) {
            throw badRequest("amount must not be negative.");
        }
    }

    /** Keeps the last four digits, e.g. "4111 1111 1111 1111" becomes "************1111". */
    static String maskCardNumber(String cardNumber) {
        String digits = digitsOf(cardNumber);
        return "*".repeat(digits.length() - 4) + digits.substring(digits.length() - 4);
    }

    private static String digitsOf(String value) {
        return value.replaceAll("[\\s-]", "");
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
