package com.petwellness.controller;

import com.petwellness.dto.PaymentRequest;
import com.petwellness.dto.PaymentVerifyRequest;
import com.petwellness.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@CrossOrigin("*")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping(value = "/create-order", produces = "application/json")
    public String createOrder(@RequestBody PaymentRequest request) throws Exception {

        JSONObject order = paymentService.createOrder(request);

        return order.toString();
    }

    @PostMapping("/verify")
    public String verifyPayment(@RequestBody PaymentVerifyRequest request) {

        return paymentService.verifyPayment(request);
    }
}
