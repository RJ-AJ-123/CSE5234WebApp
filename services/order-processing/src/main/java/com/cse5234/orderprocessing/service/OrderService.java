package com.cse5234.orderprocessing.service;

import com.cse5234.orderprocessing.client.InventoryClient;
import com.cse5234.orderprocessing.client.PaymentClient;
import com.cse5234.orderprocessing.dto.OrderRequest;
import com.cse5234.orderprocessing.event.ShippingEventPublisher;
import com.cse5234.orderprocessing.repository.OrderRepository;
import com.cse5234.orderprocessing.repository.OrderRepository.OrderLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final InventoryClient inventoryClient;
    private final PaymentClient paymentClient;
    private final OrderRepository orderRepository;
    private final ShippingEventPublisher shippingEventPublisher;

    public OrderService(InventoryClient inventoryClient, PaymentClient paymentClient,
                        OrderRepository orderRepository, ShippingEventPublisher shippingEventPublisher) {
        this.inventoryClient = inventoryClient;
        this.paymentClient = paymentClient;
        this.orderRepository = orderRepository;
        this.shippingEventPublisher = shippingEventPublisher;
    }

    /**
     * Lab 9 flow: (1) check stock with inventory, (2) post the payment to the payment service
     * (both synchronous), (3) save the order with the payment token, then (4) publish a
     * ShippingRequested event to EventBridge for the shipping service (asynchronous).
     */
    public ResponseEntity<Map<String, Object>> processOrder(OrderRequest order) {
        validateOrder(order);
        Map<String, Integer> quantities = mergeQuantities(order.items());

        // 1. Validate available quantity for each line item.
        List<OrderLine> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<String, Integer> line : quantities.entrySet()) {
            InventoryClient.InventoryItem item;
            try {
                item = inventoryClient.getItem(line.getKey());
            } catch (RestClientException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to check inventory.");
            }
            if (line.getValue() > item.availableQuantity()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                        "productId", line.getKey(),
                        "availableQuantity", item.availableQuantity()
                ));
            }
            lines.add(new OrderLine(line.getKey(), item.name(), line.getValue()));
            total = total.add(item.price().multiply(BigDecimal.valueOf(line.getValue())));
        }

        // 2. Pay. Card details go to the payment service only; the order keeps the token.
        String paymentToken;
        try {
            paymentToken = paymentClient.pay(order.payment(), total.setScale(2, RoundingMode.HALF_UP));
        } catch (PaymentClient.PaymentDeclinedException exception) {
            throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "The payment was declined.");
        } catch (RestClientException exception) {
            log.error("Payment service call failed", exception);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to process the payment.");
        }

        // 3. Persist the validated, paid order.
        long orderId;
        try {
            orderId = orderRepository.save(order.shipping(), paymentToken, lines);
        } catch (DataAccessException exception) {
            log.error("Failed to save order paid with token {}", paymentToken, exception);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to save the order.");
        }
        String confirmationNumber = confirmationNumber(orderId);

        // 4. Ask for shipping asynchronously. The order is already paid and saved, so a
        // publishing failure is logged for follow-up rather than failing the customer's order.
        try {
            shippingEventPublisher.publish(confirmationNumber, order.shipping(), lines);
        } catch (RuntimeException exception) {
            log.error("Failed to publish the shipping event for {}", confirmationNumber, exception);
        }

        return ResponseEntity.ok(Map.of("confirmationNumber", confirmationNumber));
    }

    /** Validate the whole request before making any inventory calls. */
    private void validateOrder(OrderRequest order) {
        if (order == null || order.items() == null || order.items().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An order must contain at least one item.");
        }

        var payment = order.payment();
        if (payment == null || hasBlank(payment.cardNumber(), payment.expirationDate(),
                payment.cvvCode(), payment.cardHolderName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All payment fields are required.");
        }

        var shipping = order.shipping();
        if (shipping == null || hasBlank(shipping.name(), shipping.addressLine1(),
                shipping.city(), shipping.state(), shipping.zip())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All shipping fields except addressLine2 are required.");
        }

        for (var item : order.items()) {
            if (item == null || hasBlank(item.productId())
                    || item.quantity() == null || item.quantity() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each item needs a product ID and a positive quantity.");
            }
        }
    }

    /** The confirmation number is the saved CUSTOMER_ORDER.ID, e.g. 42 becomes CONF-000042. */
    static String confirmationNumber(long orderId) {
        return String.format("CONF-%06d", orderId);
    }

    /**
     * Sums quantities per product, in first-seen order, so a product split across several lines
     * is checked against stock once with its total. IDs are trimmed and lower-cased because the
     * inventory service matches product IDs ignoring case (p2 and P2 are the same product).
     */
    static Map<String, Integer> mergeQuantities(List<OrderRequest.OrderItemRequest> items) {
        Map<String, Integer> quantities = new LinkedHashMap<>();
        for (var item : items) {
            String productId = item.productId().trim().toLowerCase(Locale.ROOT);
            try {
                quantities.merge(productId, item.quantity(), Math::addExact);
            } catch (ArithmeticException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item quantity is too large.");
            }
        }
        return quantities;
    }

    private boolean hasBlank(String... values) {
        for (String value : values) {
            if (value == null || value.isBlank()) {
                return true;
            }
        }
        return false;
    }
}
