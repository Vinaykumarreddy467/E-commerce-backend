package com.ecommerce.service;

public interface CartitemService {
	public void addToCart(Long productId, int quantity);
	public void removeFromCart(Long productId);
	public void updateCartItem(Long productId, int quantity);
	public void clearCart();

}
