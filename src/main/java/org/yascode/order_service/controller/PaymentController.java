package org.yascode.order_service.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.yascode.order_service.model.payment.PaymentRequest;
import org.yascode.order_service.model.payment.PaymentResult;
import org.yascode.order_service.service.payment.PaymentService;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public PaymentResult pay(@RequestBody PaymentRequest request) {
        return service.start(request);
    }
}
