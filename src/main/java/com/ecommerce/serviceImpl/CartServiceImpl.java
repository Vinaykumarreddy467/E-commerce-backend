package com.ecommerce.serviceImpl;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.service.CartService;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    @Autowired private CartRepository cartRepository;
    @Autowired private ProductRepository productRepository;

    @Override
    public void addToCart(Long userId, Long productId, int quantity) {
        // Find cart by userId instead of productId
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Cart not found for user: " + userId));

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));

        // Check if the product is already in this specific cart
        Optional<CartItem> existingItem = cart.getCartItems().stream()
            .filter(item -> item.getProduct().getId().equals(productId))
            .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + quantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setCart(cart); // Link item back to the cart
            cart.getCartItems().add(newItem);
        }
        cartRepository.save(cart);
    }

    @Override
    public void removeFromCart(Long userId,Long productId) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Cart not found"));
        
        // Removes item from list; orphanRemoval=true in Entity handles DB deletion
        cart.getCartItems().removeIf(item -> item.getProduct().getId().equals(productId));
        cartRepository.save(cart);
    }


	@Override
	public void updateCartItem(Long userId, Long productId, int quantity) {
		// TODO Auto-generated method stub
		  Cart cart = cartRepository.findByUserId(userId)
		            .orElseThrow(() -> new RuntimeException("Cart not found"));

		  CartItem item = cart.getCartItems().stream()
		            .filter(cartItem -> cartItem.getProduct().getId().equals(productId))
		            .findFirst()
		            .orElseThrow(() -> new RuntimeException("Product not found in cart"));
		        if (quantity <= 0) {
		            cart.getCartItems().remove(item);
		        } else {
		            item.setQuantity(quantity);
		        }
		        cartRepository.save(cart);
		
	}

	@Override
	public void clearCart(Long userId) {
		// TODO Auto-generated method stub
		 Cart cart = cartRepository.findByUserId(userId)
		            .orElseThrow(() -> new RuntimeException("Cart not found"));
		 cart.getCartItems().clear();
		 cartRepository.save(cart);
		
		
	}

}
