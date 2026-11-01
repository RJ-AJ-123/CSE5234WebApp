package com.cse5234.orderprocessing.repository;

import com.cse5234.orderprocessing.dto.OrderRequest.PaymentRequest;
import com.cse5234.orderprocessing.dto.OrderRequest.ShippingRequest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Saves orders to the Lab 8 order tables (see db/order-schema.sql). */
@Repository
public class OrderRepository {

    /** One line of a saved order; the item name comes from inventory, not from the client. */
    public record OrderLine(String productId, String itemName, int quantity) {
    }

    private final JdbcClient jdbc;

    public OrderRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Inserts SHIPPING_INFO, PAYMENT_INFO, CUSTOMER_ORDER and one CUSTOMER_ORDER_LINE_ITEM per line
     * in one transaction, so a failure leaves no partial order. Returns the new CUSTOMER_ORDER.ID.
     * Payment details are not stored in full: CARD_NUM keeps only the last four digits and CVV
     * stays NULL, because CVVs must not be kept after a transaction.
     */
    @Transactional
    public long save(ShippingRequest shipping, PaymentRequest payment, List<OrderLine> lines) {
        long shippingId = insert(jdbc.sql("""
                        INSERT INTO SHIPPING_INFO (ADDRESS1, ADDRESS2, CITY, STATE, POSTAL_CODE)
                        VALUES (:address1, :address2, :city, :state, :postalCode)
                        """)
                .param("address1", shipping.addressLine1())
                .param("address2", shipping.addressLine2())
                .param("city", shipping.city())
                .param("state", shipping.state())
                .param("postalCode", shipping.zip()));

        long paymentId = insert(jdbc.sql("""
                        INSERT INTO PAYMENT_INFO (HOLDER_NAME, CARD_NUM, EXP_DATE, CVV)
                        VALUES (:holderName, :cardNum, :expDate, :cvv)
                        """)
                .param("holderName", payment.cardHolderName())
                .param("cardNum", maskCardNumber(payment.cardNumber()))
                .param("expDate", payment.expirationDate())
                .param("cvv", null));

        // STATUS is left to its column default ('New'); the form has no email yet.
        long orderId = insert(jdbc.sql("""
                        INSERT INTO CUSTOMER_ORDER (CUSTOMER_NAME, SHIPPING_INFO_ID_FK, PAYMENT_INFO_ID_FK)
                        VALUES (:customerName, :shippingId, :paymentId)
                        """)
                .param("customerName", shipping.name())
                .param("shippingId", shippingId)
                .param("paymentId", paymentId));

        for (OrderLine line : lines) {
            jdbc.sql("""
                            INSERT INTO CUSTOMER_ORDER_LINE_ITEM (PRODUCT_ID, ITEM_NAME, QUANTITY, CUSTOMER_ORDER_ID_FK)
                            VALUES (:productId, :itemName, :quantity, :orderId)
                            """)
                    .param("productId", line.productId())
                    .param("itemName", line.itemName())
                    .param("quantity", line.quantity())
                    .param("orderId", orderId)
                    .update();
        }
        return orderId;
    }

    /** Keeps the last four digits, e.g. "4111 1111 1111 1111" becomes "************1111". */
    static String maskCardNumber(String cardNumber) {
        String digits = cardNumber.replaceAll("\\D", "");
        if (digits.length() <= 4) {
            return "*".repeat(digits.length());
        }
        return "*".repeat(digits.length() - 4) + digits.substring(digits.length() - 4);
    }

    /** Runs an INSERT and returns the generated ID. */
    private static long insert(JdbcClient.StatementSpec statement) {
        KeyHolder keys = new GeneratedKeyHolder();
        statement.update(keys, "ID");
        return keys.getKeyAs(Number.class).longValue();
    }
}
