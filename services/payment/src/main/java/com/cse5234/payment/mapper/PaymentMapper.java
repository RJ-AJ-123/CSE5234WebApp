package com.cse5234.payment.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/** SQL is defined in mapper/PaymentMapper.xml. */
@Mapper
public interface PaymentMapper {
    void insertPayment(@Param("token") String token,
                       @Param("holderName") String holderName,
                       @Param("maskedCardNumber") String maskedCardNumber,
                       @Param("expirationDate") String expirationDate,
                       @Param("amount") BigDecimal amount);
}
