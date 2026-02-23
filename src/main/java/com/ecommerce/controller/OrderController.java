package com.ecommerce.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.entity.Order;
import com.ecommerce.service.OrderService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // ─── POST /api/orders/place/{userId} ──────────────────────────────────────
    // Converts the user's cart into an Order (status = PENDING)
    @PostMapping("/place/{userId}")
    public ResponseEntity<?> placeOrder(@PathVariable Long userId) {
        try {
            orderService.placeOrder(userId);
            return ResponseEntity.ok(Map.of("message", "Order placed successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─── GET /api/orders/user/{userId} ────────────────────────────────────────
    // Full order history for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrderHistory(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrderHistory(userId));
    }

    // ─── GET /api/orders/{orderId} ────────────────────────────────────────────
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderById(@PathVariable Long orderId) {
        try {
            return ResponseEntity.ok(orderService.getOrderById(orderId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─── GET /api/orders/user/{userId}/status?status=PENDING ──────────────────
    @GetMapping("/user/{userId}/status")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable Long userId,
                                                          @RequestParam String status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(userId, status));
    }

    // ─── PUT /api/orders/{orderId}/cancel ─────────────────────────────────────
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long orderId) {
        try {
            orderService.cancelOrder(orderId);
            return ResponseEntity.ok(Map.of("message", "Order cancelled"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─── PUT /api/orders/{orderId}/complete ───────────────────────────────────
    @PutMapping("/{orderId}/complete")
    public ResponseEntity<?> completeOrder(@PathVariable Long orderId) {
        try {
            orderService.completeOrder(orderId);
            return ResponseEntity.ok(Map.of("message", "Order marked as delivered"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─── PUT /api/orders/{orderId}/status?status=SHIPPED ──────────────────────
    // Admin endpoint to manually set any valid OrderStatus
    @PutMapping("/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long orderId,
                                               @RequestParam String status) {
        try {
            orderService.updateOrderStatus(orderId, status);
            return ResponseEntity.ok(Map.of("message", "Order status updated to " + status.toUpperCase()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
