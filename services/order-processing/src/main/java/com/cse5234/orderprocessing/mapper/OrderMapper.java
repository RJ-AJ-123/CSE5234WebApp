package com.cse5234.orderprocessing.mapper;

import com.cse5234.orderprocessing.dto.OrderRequest.ShippingRequest;
import com.cse5234.orderprocessing.repository.OrderRepository.OrderLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/** Stock updates and order inserts, coordinated by the checkout transaction. */
@Mapper
public interface OrderMapper {
    int deductStock(@Param("productId") String productId, @Param("quantity") int quantity);

    Integer findAvailableQuantity(@Param("productId") String productId);

    void insertShipping(@Param("shipping") ShippingRequest shipping,
                        @Param("key") GeneratedId key);

    void insertOrder(@Param("customerName") String customerName,
                     @Param("customerEmail") String customerEmail,
                     @Param("shippingId") long shippingId,
                     @Param("paymentToken") String paymentToken,
                     @Param("totalPrice") BigDecimal totalPrice,
                     @Param("key") GeneratedId key);

    int setConfirmationNumber(@Param("orderId") long orderId,
                              @Param("confirmationNumber") String confirmationNumber);

    void insertLine(@Param("orderId") long orderId, @Param("line") OrderLine line);

    /** Mutable holder for MyBatis to write the database-generated primary key. */
    class GeneratedId {
        private long id;

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }
    }
}
