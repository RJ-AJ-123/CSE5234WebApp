package com.cse5234.orderprocessing.mapper;

import com.cse5234.orderprocessing.dto.OrderRequest.ShippingRequest;
import com.cse5234.orderprocessing.repository.OrderRepository.OrderLine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** Individual inserts; OrderRepository keeps them in one transaction. */
@Mapper
public interface OrderMapper {
    void insertShipping(@Param("shipping") ShippingRequest shipping,
                        @Param("key") GeneratedId key);

    void insertPayment(@Param("holderName") String holderName,
                       @Param("maskedCardNumber") String maskedCardNumber,
                       @Param("expirationDate") String expirationDate,
                       @Param("key") GeneratedId key);

    void insertOrder(@Param("customerName") String customerName,
                     @Param("shippingId") long shippingId,
                     @Param("paymentId") long paymentId,
                     @Param("key") GeneratedId key);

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
