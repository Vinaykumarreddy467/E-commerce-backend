package com.ecommerce.service;

import java.util.List;
import com.ecommerce.entity.Product;

public interface ProductService {
	Product addProduct(Product product);
	Product updateProduct(Product product);
	Product getProductById(Long id);
	void deleteProduct(Long id);
	List<Product> getAllProducts();
	
}
