package com.petwellness.service;

import com.petwellness.dto.PaymentRequest;
import com.petwellness.dto.PaymentVerifyRequest;
import com.petwellness.entity.Payment;
import com.petwellness.repository.PaymentRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final RazorpayClient razorpayClient;
    private final PaymentRepository paymentRepository;

    @Value("${razorpay.api.secret}")
    private String secret;

    // Create Razorpay order
    public JSONObject createOrder(PaymentRequest request) throws Exception {

        JSONObject orderRequest = new JSONObject();

        orderRequest.put("amount", request.getAmount() * 100); // amount in paise
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "pet_order_" + System.currentTimeMillis());

        Order order = razorpayClient.orders.create(orderRequest);

        // Save payment in DB with CREATED status
        Payment payment = Payment.builder()
                .razorpayOrderId(order.get("id"))
                .amount(request.getAmount())
                .status("CREATED")
                .paymentDate(LocalDateTime.now())
                .paymentMethod("ONLINE")
                .build();

        paymentRepository.save(payment);

        return order.toJson();
    }

    // Verify payment after success
    public String verifyPayment(PaymentVerifyRequest request) {

        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", request.getRazorpayOrderId());
            options.put("razorpay_payment_id", request.getRazorpayPaymentId());
            options.put("razorpay_signature", request.getRazorpaySignature());

            boolean status = Utils.verifyPaymentSignature(options, secret);

            if (!status) {
                throw new RuntimeException("Payment signature verification failed");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error verifying payment signature", e);
        }

        Payment payment = paymentRepository
                .findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setStatus("SUCCESS");
        payment.setPaymentDate(LocalDateTime.now());

        paymentRepository.save(payment);

        return "Payment Verified Successfully";
    }
}