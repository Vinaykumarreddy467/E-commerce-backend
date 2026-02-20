package com.ecommerce.service;

import java.util.List;
import org.springframework.stereotype.Service;

import com.ecommerce.entity.Product;

@Service
public interface ProductService {
	Product addProduct(Product product);
	Product updateProduct(Product product);
	Product getProductById(Long id);
	void deleteProduct(Long id);
	List<Product> getAllProducts();
	
}
