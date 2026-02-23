package com.ecommerce.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.entity.Cart;
import com.ecommerce.service.CartService;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    // ─── GET /api/cart/{userId} ────────────────────────────────────────────────
    @GetMapping("/{userId}")
    public ResponseEntity<?> getCart(@PathVariable Long userId) {
        try {
            Cart cart = cartService.getCartByUserId(userId);
            return ResponseEntity.ok(cart);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─── POST /api/cart/{userId}/add?productId=1&quantity=2 ───────────────────
    @PostMapping("/{userId}/add")
    public ResponseEntity<?> addToCart(@PathVariable Long userId,
                                       @RequestParam Long productId,
                                       @RequestParam int quantity) {
        try {
            cartService.addToCart(userId, productId, quantity);
            return ResponseEntity.ok(Map.of("message", "Product added to cart"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─── DELETE /api/cart/{userId}/remove/{productId} ─────────────────────────
    @DeleteMapping("/{userId}/remove/{productId}")
    public ResponseEntity<?> removeFromCart(@PathVariable Long userId,
                                            @PathVariable Long productId) {
        try {
            cartService.removeFromCart(userId, productId);
            return ResponseEntity.ok(Map.of("message", "Product removed from cart"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─── PUT /api/cart/{userId}/update/{productId}?quantity=3 ─────────────────
    @PutMapping("/{userId}/update/{productId}")
    public ResponseEntity<?> updateCartItem(@PathVariable Long userId,
                                            @PathVariable Long productId,
                                            @RequestParam int quantity) {
        try {
            cartService.updateCartItem(userId, productId, quantity);
            return ResponseEntity.ok(Map.of("message", "Cart updated"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─── DELETE /api/cart/{userId}/clear ──────────────────────────────────────
    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<?> clearCart(@PathVariable Long userId) {
        try {
            cartService.clearCart(userId);
            return ResponseEntity.ok(Map.of("message", "Cart cleared"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
