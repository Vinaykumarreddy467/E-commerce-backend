package com.ecommerce.serviceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.service.CartitemService;

@Service
public class CartitemServiceImpl implements CartitemService {
	
	@Autowired
	private CartItemRepository cartItemRepository;
	@Autowired
	private ProductRepository productRepository;
	
	@Override
	public void addToCart(Long productId, int quantity) {
		// TODO Auto-generated method stub
		Product product = productRepository.findById(productId).orElse(null);
		if (product != null) {
			CartItem cartItem = new CartItem();
			cartItem.setProduct(product);
			cartItem.setQuantity(quantity);
			cartItemRepository.save(cartItem);
		} else {
			throw new RuntimeException("Product with id " + productId + " not found.");
		}
		
	}

	@Override
	public void removeFromCart(Long productId) {
		// TODO Auto-generated method stub
		 CartItem cartItem = cartItemRepository.findAll().stream()
	                .filter(item -> item.getProduct().getId().equals(productId))
	                .findFirst()
	                .orElse(null);
	        if (cartItem != null) {
	            cartItemRepository.delete(cartItem);
	        } else {
	            throw new RuntimeException("Cart item with product id " + productId + " not found.");
	        }	
	}

	@Override
	public void updateCartItem(Long productId, int quantity) {
		// TODO Auto-generated method stub
		 CartItem cartItem = cartItemRepository.findAll().stream()
	                .filter(item -> item.getProduct().getId().equals(productId))
	                .findFirst()
	                .orElse(null);
	        if (cartItem != null) {
	            cartItem.setQuantity(quantity);
	            cartItemRepository.save(cartItem);
	        } else {
	            throw new RuntimeException("Cart item with product id " + productId + " not found.");
	        }
	}

	@Override
	public void clearCart() {
		// TODO Auto-generated method stub
		cartItemRepository.deleteAll();		
	}	
	
	

}
