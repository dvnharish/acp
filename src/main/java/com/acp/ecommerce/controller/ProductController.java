package com.acp.ecommerce.controller;

import com.acp.ecommerce.model.Product;
import com.acp.ecommerce.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/products")
@CrossOrigin(origins = "http://localhost:3000")
public class ProductController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);
    
    @Autowired
    private ProductService productService;
    
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "false") boolean availableOnly) {
        
        logger.info("GET /products - category: {}, search: {}, availableOnly: {}", 
                   category, search, availableOnly);
        
        List<Product> products;
        
        if (search != null && !search.trim().isEmpty()) {
            products = productService.searchProducts(search.trim());
        } else if (category != null && !category.trim().isEmpty()) {
            products = productService.getProductsByCategory(category.trim());
        } else if (availableOnly) {
            products = productService.getAvailableProducts();
        } else {
            products = productService.getAllProducts();
        }
        
        logger.info("Returning {} products", products.size());
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        logger.info("GET /products/{}", id);
        
        Optional<Product> product = productService.getProductById(id);
        
        if (product.isPresent()) {
            logger.info("Found product: {}", product.get().getName());
            return ResponseEntity.ok(product.get());
        } else {
            logger.warn("Product not found with id: {}", id);
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        logger.info("GET /products/categories");
        
        List<String> categories = productService.getAllCategories();
        logger.info("Returning {} categories", categories.size());
        
        return ResponseEntity.ok(categories);
    }
}