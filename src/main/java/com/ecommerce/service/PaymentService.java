package com.ecommerce.service;

import com.ecommerce.entity.Payment;

public  interface PaymentService {
	
	 String createRazorpayOrder(Long orderId);

	 void verifyPayment(String razorpayOrderId,
	                       String razorpayPaymentId,
	                       String razorpaySignature);

	 Payment getPaymentByOrder(Long orderId);

}
