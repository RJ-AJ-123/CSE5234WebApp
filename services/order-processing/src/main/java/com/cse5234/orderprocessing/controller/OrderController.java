package com.cse5234.orderprocessing.controller;

import com.cse5234.orderprocessing.service.OrderService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order-processing")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // TODO: Add POST /order with an OrderRequest body and delegate to orderService.
}
