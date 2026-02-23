package com.ecommerce.service;

import com.ecommerce.entity.Cart;

public interface CartService {

    void addToCart(Long userId, Long productId, int quantity);

    void removeFromCart(Long userId, Long productId);

    void updateCartItem(Long userId, Long productId, int quantity);

    void clearCart(Long userId);

    // Added: retrieve cart for a user
    Cart getCartByUserId(Long userId);
}
