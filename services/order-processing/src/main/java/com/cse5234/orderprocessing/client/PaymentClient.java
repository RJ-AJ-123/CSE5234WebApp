package com.cse5234.orderprocessing.client;

import com.cse5234.orderprocessing.dto.OrderRequest.PaymentRequest;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;

/**
 * HTTP client for the independent payment-processing service (Lab 9, synchronous integration).
 * The card details are forwarded once; only the returned token is stored with the order.
 */
@Component
public class PaymentClient {

    private final RestClient client;

    public PaymentClient(RestClient.Builder builder, @Value("${payment.base-url}") String baseUrl,
                         @Value("${payment.timeout-seconds:15}") int timeoutSeconds) {
        var requestFactory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5)).build());
        requestFactory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));
        this.client = builder.baseUrl(baseUrl).requestFactory(requestFactory).build();
    }

    /**
     * Posts the payment and returns its confirmation token.
     *
     * @throws PaymentDeclinedException if the payment service rejects the payment (HTTP 4xx)
     * @throws RestClientException if the payment service cannot be reached or fails
     */
    public String pay(PaymentRequest payment, BigDecimal amount) {
        var body = new PaymentCall(payment.cardNumber(), payment.expirationDate(), payment.cvvCode(),
                payment.cardHolderName(), amount);

        PaymentResult result = client.post()
                .uri("/payment")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                    throw new PaymentDeclinedException();
                })
                .body(PaymentResult.class);

        if (result == null || result.confirmationToken() == null || result.confirmationToken().isBlank()) {
            throw new RestClientException("Payment response must contain a confirmationToken.");
        }
        return result.confirmationToken();
    }

    /** The JSON accepted by POST /payment. */
    record PaymentCall(String cardNumber, String expirationDate, String cvvCode,
                       String cardHolderName, BigDecimal amount) {
        @Override
        public String toString() {
            return "PaymentCall[redacted]";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record PaymentResult(String confirmationToken) {
    }

    /** The payment service rejected the card details. */
    public static class PaymentDeclinedException extends RuntimeException {
        public PaymentDeclinedException() {
            super("The payment was declined.");
        }
    }
}
