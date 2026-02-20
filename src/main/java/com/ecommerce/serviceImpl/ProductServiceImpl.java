package com.ecommerce.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.service.ProductService;
public class ProductServiceImpl implements ProductService {
	
	@Autowired
	private ProductRepository productRepository;

	@Override
	public Product addProduct(Product product) {
		// TODO Auto-generated method stub
		Product savedProduct = productRepository.save(product);
		
		return savedProduct;
	}

	@Override
	public Product updateProduct(Product product) {
		// TODO Auto-generated method stub
		 Product existingProduct = productRepository.findById(product.getId()).orElse(null);
	        if (existingProduct != null) {
	            existingProduct.setTitle(product.getTitle());
	            existingProduct.setPrice(product.getPrice());
	            existingProduct.setDescription(product.getDescription());
	            existingProduct.setImageURL(product.getImageURL());
	            existingProduct.setCategory(product.getCategory());
	            
	            return productRepository.save(existingProduct);
	        }
		return null;
	}

	@Override
	public Product getProductById(Long id) {
		// TODO Auto-generated method stub
		 Product product = productRepository.findById(id).orElse(null);
	        if (product != null) {
	            return product;
	        }
		return null;
	}

	@Override
	public void deleteProduct(Long id) {
			// TODO Auto-generated method stub
		 if (productRepository.existsById(id)) {
	            productRepository.deleteById(id);
	        }
		 else {
	            throw new RuntimeException("Product with id " + id + " not found.");
	        }
		
	}

	@Override
	public List<Product> getAllProducts() {
		// TODO Auto-generated method stub
		 List<Product> products = productRepository.findAll();
		 return products;
	}
	

	
}
