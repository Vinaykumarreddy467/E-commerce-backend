package com.ecommerce.serviceImpl;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.entity.Payment;
import com.ecommerce.entity.PaymentStatus;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.service.PaymentService;
import com.razorpay.RazorpayClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Value("${razorpay.key.id}")
    private String razorpayKey;

    @Value("${razorpay.key.secret}")
    private String razorpaySecret;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Step 1 — Called when the user clicks "Pay Now".
     * Creates a Razorpay Order and saves a PENDING Payment record.
     * Returns the Razorpay orderId to pass to the frontend checkout widget.
     */
    @Override
    public String createRazorpayOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));

        // Guard: don't create duplicate payments for the same order
        paymentRepository.findByOrderId(orderId).ifPresent(p -> {
            throw new RuntimeException("Payment already exists for order: " + orderId);
        });

        try {
            RazorpayClient razorpay = new RazorpayClient(razorpayKey, razorpaySecret);

            JSONObject options = new JSONObject();
            // Razorpay expects amount in paise (1 INR = 100 paise)
            options.put("amount", (int) (order.getTotalAmount() * 100));
            options.put("currency", "INR");
            options.put("receipt", "receipt_order_" + orderId);

            // Optional notes visible in Razorpay dashboard
            JSONObject notes = new JSONObject();
            notes.put("orderId", orderId);
            options.put("notes", notes);

            com.razorpay.Order razorpayOrder = razorpay.orders.create(options);
            String razorpayOrderId = razorpayOrder.get("id");

            // Save payment record in PENDING state
            Payment payment = new Payment();
            payment.setOrder(order);
            payment.setAmount(order.getTotalAmount());
            payment.setPaymentStatus(PaymentStatus.PENDING);
            payment.setRazorpayOrderId(razorpayOrderId);

            paymentRepository.save(payment);

            return razorpayOrderId;

        } catch (Exception e) {
            throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage(), e);
        }
    }

    /**
     * Step 2 — Called by the frontend after successful payment in Razorpay widget.
     * Verifies the HMAC-SHA256 signature to confirm the payment is genuine.
     *
     * Razorpay signature algorithm:
     *   signature = HMAC_SHA256(razorpayOrderId + "|" + razorpayPaymentId, keySecret)
     */
    @Override
    public void verifyPayment(String razorpayOrderId,
                              String razorpayPaymentId,
                              String razorpaySignature) {

        // FIX: Implemented proper HMAC-SHA256 signature verification
        String generatedSignature = generateHmacSHA256(
            razorpayOrderId + "|" + razorpayPaymentId,
            razorpaySecret
        );

        if (!generatedSignature.equals(razorpaySignature)) {
            // Mark payment as FAILED and do NOT update order
            paymentRepository.findByRazorpayOrderId(razorpayOrderId)
                .ifPresent(p -> {
                    p.setPaymentStatus(PaymentStatus.FAILED);
                    paymentRepository.save(p);
                });
            throw new RuntimeException("Payment verification failed: invalid signature");
        }

        // Signature verified — mark payment as SUCCESS
        Payment payment = paymentRepository.findByRazorpayOrderId(razorpayOrderId)
            .orElseThrow(() -> new RuntimeException("Payment record not found for Razorpay order: " + razorpayOrderId));

        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setRazorpayPaymentId(razorpayPaymentId);
        paymentRepository.save(payment);

        // Advance order status to SHIPPED after confirmed payment
        Order order = payment.getOrder();
        order.setStatus(OrderStatus.SHIPPED);
        orderRepository.save(order);
    }

    @Override
    public Payment getPaymentByOrder(Long orderId) {
        // FIX: Uses proper repository query instead of findAll() stream scan
        return paymentRepository.findByOrderId(orderId)
            .orElseThrow(() -> new RuntimeException("Payment not found for order id: " + orderId));
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    /**
     * Generates a lowercase hex HMAC-SHA256 hash.
     * This is the algorithm Razorpay uses to sign webhook payloads and payment callbacks.
     */
    private String generateHmacSHA256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"
            );
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error generating HMAC-SHA256 signature", e);
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
