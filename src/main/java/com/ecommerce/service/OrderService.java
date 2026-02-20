package com.ecommerce.service;

import java.util.List;

import com.ecommerce.entity.Order;

public interface OrderService {
	void placeOrder(Long userId);
	public void cancelOrder(Long orderId);
	public void completeOrder(Long orderId);
	public void updateOrderStatus(Long orderId, String status);
	
	List<Order> getOrderHistory(Long userId);

	Order getOrderById(Long orderId);

	List<Order> getOrdersByStatus(Long userId, String status);
	
}
