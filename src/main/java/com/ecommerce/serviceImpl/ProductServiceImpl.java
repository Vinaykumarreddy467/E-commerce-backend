package com.ecommerce.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.service.ProductService;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    @Override
    public Product updateProduct(Product product) {
        Product existing = productRepository.findById(product.getId())
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + product.getId()));

        existing.setTitle(product.getTitle());
        existing.setPrice(product.getPrice());
        existing.setDescription(product.getDescription());
        existing.setImageURL(product.getImageURL());
        existing.setCategory(product.getCategory());

        return productRepository.save(existing);
    }

    @Override
    public Product getProductById(Long id) {
        // FIX: Was silently returning null; now throws a clear exception
        return productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    @Override
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}
