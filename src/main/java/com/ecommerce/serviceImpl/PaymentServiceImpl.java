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

    @Override
    public String createRazorpayOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        try {
            RazorpayClient razorpay = new RazorpayClient(razorpayKey, razorpaySecret);

            JSONObject options = new JSONObject();
            options.put("amount", order.getTotalAmount() * 100); // paise
            options.put("currency", "INR");
            options.put("receipt", "order_" + orderId);

            com.razorpay.Order razorpayOrder = razorpay.orders.create(options);

            Payment payment = new Payment();
            payment.setOrder(order);
            payment.setAmount(order.getTotalAmount());
            payment.setPaymentStatus(PaymentStatus.PENDING);
            payment.setRazorpayOrderId(razorpayOrder.get("id"));

            paymentRepository.save(payment);

            return razorpayOrder.get("id");

        } catch (Exception e) {
            throw new RuntimeException("Razorpay error", e);
        }
    }

    @Override
    public void verifyPayment(String razorpayOrderId,
                              String razorpayPaymentId,
                              String razorpaySignature) {

        Payment payment = paymentRepository
                .findAll()
                .stream()
                .filter(p -> p.getRazorpayOrderId().equals(razorpayOrderId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        // TODO: Verify signature using HMAC SHA256

        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setRazorpayPaymentId(razorpayPaymentId);

        paymentRepository.save(payment);

        Order order = payment.getOrder();
        order.setStatus(OrderStatus.SHIPPED);
    }

    @Override
    public Payment getPaymentByOrder(Long orderId) {

        return paymentRepository.findAll()
                .stream()
                .filter(p -> p.getOrder().getId().equals(orderId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }
}