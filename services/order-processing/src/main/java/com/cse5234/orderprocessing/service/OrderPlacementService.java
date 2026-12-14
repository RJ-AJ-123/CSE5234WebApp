package com.cse5234.orderprocessing.service;

import com.cse5234.orderprocessing.client.PaymentClient;
import com.cse5234.orderprocessing.dto.OrderRequest;
import com.cse5234.orderprocessing.mapper.OrderMapper;
import com.cse5234.orderprocessing.repository.OrderRepository;
import com.cse5234.orderprocessing.repository.OrderRepository.OrderLine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/** Uses the existing shared storefront database to commit stock and the order together. */
@Service
public class OrderPlacementService {
    private static final Logger log = LoggerFactory.getLogger(OrderPlacementService.class);
    private final OrderMapper mapper;
    private final OrderRepository repository;
    private final PaymentClient paymentClient;

    public OrderPlacementService(OrderMapper mapper, OrderRepository repository, PaymentClient paymentClient) {
        this.mapper = mapper;
        this.repository = repository;
        this.paymentClient = paymentClient;
    }

    // A separate Spring bean ensures the transaction commits before OrderService publishes shipping.
    // Payment is a remote service: its charge cannot be rolled back by this database transaction.
    @Transactional
    public long place(OrderRequest order, List<OrderLine> lines, BigDecimal total) {
        // Match the batch job's lock order to reduce deadlocks between overlapping purchases.
        for (OrderLine line : lines.stream().sorted(Comparator.comparing(OrderLine::productId)).toList()) {
            if (mapper.deductStock(line.productId(), line.quantity()) != 1) {
                Integer available = mapper.findAvailableQuantity(line.productId());
                throw new StockShortageException(line.productId(), available == null ? 0 : available);
            }
        }

        // Insufficient stock never reaches payment. A declined payment rolls back all stock changes.
        String paymentToken = paymentClient.pay(order.payment(), total);
        try {
            return repository.save(order.shipping(), paymentToken, lines, total);
        } catch (DataAccessException exception) {
            log.error("Order persistence failed after payment {}; reconcile this payment before retrying", paymentToken, exception);
            throw exception;
        }
    }
}
