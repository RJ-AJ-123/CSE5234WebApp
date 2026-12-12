package com.cse5234.payment.service;

import com.cse5234.payment.dto.PaymentRequest;
import com.cse5234.payment.mapper.PaymentMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class PaymentServiceTest {

    private final PaymentMapper mapper = mock(PaymentMapper.class);
    private final PaymentService service = new PaymentService(mapper);

    private static PaymentRequest card(String number, String cvv, String amount) {
        return new PaymentRequest(number, "12/30", cvv, " Ada Lovelace ",
                amount == null ? null : new BigDecimal(amount));
    }

    @Test
    void validPaymentIsRecordedWithAMaskedCardAndReturnsAToken() {
        String token = service.process(card("4111 1111 1111 1111", "123", "209.50"));

        assertThat(token).startsWith("PAY-");
        verify(mapper).insertPayment(token, "Ada Lovelace", "************1111", "12/30", new BigDecimal("209.50"));
    }

    @Test
    void maskKeepsOnlyTheLastFourDigits() {
        assertThat(PaymentService.maskCardNumber("5555-5555-5555-4444")).isEqualTo("************4444");
        assertThat(PaymentService.maskCardNumber("378282246310005")).isEqualTo("***********0005");
    }

    @Test
    void missingFieldsAreRejected() {
        assertBadRequest(new PaymentRequest(null, "12/30", "123", "Ada", BigDecimal.ONE));
        assertBadRequest(new PaymentRequest("4111111111111111", "12/30", "123", " ", BigDecimal.ONE));
    }

    @Test
    void cardNumberMustHave12To19Digits() {
        assertBadRequest(card("4111 1111", "123", "1.00"));
        assertBadRequest(card("4111 1111 1111 111x", "123", "1.00"));
    }

    @Test
    void cvvMustBe3Or4Digits() {
        assertBadRequest(card("4111111111111111", "12", "1.00"));
        assertBadRequest(card("4111111111111111", "12345", "1.00"));
    }

    @Test
    void negativeAmountIsRejected() {
        assertBadRequest(card("4111111111111111", "123", "-0.01"));
    }

    private void assertBadRequest(PaymentRequest request) {
        assertThatThrownBy(() -> service.process(request))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        verifyNoInteractions(mapper);
    }
}
