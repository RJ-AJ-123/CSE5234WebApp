package com.cse5234.ship.controller;

import com.cse5234.ship.dto.ShippingRequest;
import com.cse5234.ship.dto.ShippingResponse;
import com.cse5234.ship.service.ShippingService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** API Gateway route: POST /shipping (synchronous entry point; orders use the event instead). */
@RestController
public class ShippingController {

    private final ShippingService shippingService;

    public ShippingController(ShippingService shippingService) {
        this.shippingService = shippingService;
    }

    @CrossOrigin(origins = "*")
    @PostMapping(value = "/shipping", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    // Return ResponseEntity, not the bare record: with the Lambda web adapter a bare return
    // value never completes the response and the invocation hangs until it times out.
    public ResponseEntity<ShippingResponse> ship(@RequestBody ShippingRequest request) {
        return ResponseEntity.ok(new ShippingResponse(shippingService.startShipment(request)));
    }
}
