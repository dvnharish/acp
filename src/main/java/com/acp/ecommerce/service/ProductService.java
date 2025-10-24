package com.acp.ecommerce.service;

import com.acp.ecommerce.model.Product;
import com.acp.ecommerce.repository.ProductRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProductService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @PostConstruct
    public void initializeProducts() {
        if (productRepository.count() == 0) {
            loadSampleProducts();
        }
    }
    
    public List<Product> getAllProducts() {
        logger.debug("Fetching all products");
        return productRepository.findAll();
    }
    
    public Optional<Product> getProductById(Long id) {
        logger.debug("Fetching product with id: {}", id);
        return productRepository.findById(id);
    }
    
    public List<Product> getAvailableProducts() {
        logger.debug("Fetching available products");
        return productRepository.findAvailableProducts();
    }
    
    public List<Product> getProductsByCategory(String category) {
        logger.debug("Fetching products by category: {}", category);
        return productRepository.findByCategory(category);
    }
    
    public List<Product> searchProducts(String keyword) {
        logger.debug("Searching products with keyword: {}", keyword);
        return productRepository.findByKeyword(keyword);
    }
    
    public List<String> getAllCategories() {
        logger.debug("Fetching all product categories");
        return productRepository.findAllCategories();
    }
    
    private void loadSampleProducts() {
        try {
            logger.info("Loading sample products from JSON file");
            ClassPathResource resource = new ClassPathResource("data/products.json");
            InputStream inputStream = resource.getInputStream();
            
            List<Map<String, Object>> productData = objectMapper.readValue(
                inputStream, new TypeReference<List<Map<String, Object>>>() {}
            );
            
            for (Map<String, Object> data : productData) {
                Product product = new Product();
                product.setName((String) data.get("name"));
                product.setDescription((String) data.get("description"));
                product.setPrice(new BigDecimal(data.get("price").toString()));
                product.setImageUrl((String) data.get("imageUrl"));
                product.setStockQuantity((Integer) data.get("stockQuantity"));
                product.setCategory((String) data.get("category"));
                
                @SuppressWarnings("unchecked")
                Map<String, String> attributes = (Map<String, String>) data.get("attributes");
                if (attributes != null) {
                    product.setAttributes(attributes);
                }
                
                productRepository.save(product);
            }
            
            logger.info("Successfully loaded {} sample products", productData.size());
            
        } catch (IOException e) {
            logger.error("Failed to load sample products", e);
            throw new RuntimeException("Failed to initialize sample products", e);
        }
    }
}