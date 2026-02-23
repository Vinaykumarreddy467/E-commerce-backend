package com.ecommerce.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.entity.Payment;
import com.ecommerce.service.PaymentService;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * Step 1 — Create a Razorpay order for a given internal Order.
     *
     * Call this when the user clicks "Proceed to Pay".
     * Returns the Razorpay orderId (rzp_order_id) that you pass to the
     * frontend Razorpay checkout widget.
     *
     * POST /api/payments/create/{orderId}
     *
     * Example response:
     *   { "razorpayOrderId": "order_OAbc123xyz" }
     */
    @PostMapping("/create/{orderId}")
    public ResponseEntity<?> createPayment(@PathVariable Long orderId) {
        try {
            String razorpayOrderId = paymentService.createRazorpayOrder(orderId);
            return ResponseEntity.ok(Map.of("razorpayOrderId", razorpayOrderId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Step 2 — Verify payment after the Razorpay widget closes successfully.
     *
     * The frontend receives razorpay_order_id, razorpay_payment_id, and
     * razorpay_signature from the Razorpay callback and forwards them here.
     * The server verifies the HMAC-SHA256 signature to confirm authenticity.
     *
     * POST /api/payments/verify
     * Body:
     * {
     *   "razorpayOrderId"   : "order_OAbc123xyz",
     *   "razorpayPaymentId" : "pay_OAbc456def",
     *   "razorpaySignature" : "3b5e2a..."
     * }
     *
     * On success: Payment → SUCCESS, Order → SHIPPED
     * On failure: Payment → FAILED, exception thrown
     */
    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String, String> payload) {
        try {
            String razorpayOrderId   = payload.get("razorpayOrderId");
            String razorpayPaymentId = payload.get("razorpayPaymentId");
            String razorpaySignature = payload.get("razorpaySignature");

            if (razorpayOrderId == null || razorpayPaymentId == null || razorpaySignature == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "razorpayOrderId, razorpayPaymentId and razorpaySignature are required"));
            }

            paymentService.verifyPayment(razorpayOrderId, razorpayPaymentId, razorpaySignature);

            return ResponseEntity.ok(Map.of("message", "Payment verified successfully. Order is now SHIPPED."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get payment details for an internal order.
     *
     * GET /api/payments/order/{orderId}
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getPaymentByOrder(@PathVariable Long orderId) {
        try {
            Payment payment = paymentService.getPaymentByOrder(orderId);
            return ResponseEntity.ok(payment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
