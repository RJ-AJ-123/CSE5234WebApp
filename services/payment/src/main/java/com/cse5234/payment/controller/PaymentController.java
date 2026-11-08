package com.cse5234.payment.controller;

import com.cse5234.payment.dto.PaymentRequest;
import com.cse5234.payment.dto.PaymentResponse;
import com.cse5234.payment.service.PaymentService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** API Gateway route: POST /payment. */
@RestController
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @CrossOrigin(origins = "*")
    @PostMapping(value = "/payment", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // Return ResponseEntity, not the bare record: with the Lambda web adapter a bare return
    // value never completes the response and the invocation hangs until it times out.
    public ResponseEntity<PaymentResponse> pay(@RequestBody PaymentRequest payment) {
        return ResponseEntity.ok(new PaymentResponse(paymentService.process(payment)));
    }
}
