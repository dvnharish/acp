package com.acp.ecommerce.service;

import com.acp.ecommerce.dto.*;
import com.acp.ecommerce.model.Address;
import com.acp.ecommerce.model.Product;
import com.acp.ecommerce.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class CartService {
    
    private static final Logger logger = LoggerFactory.getLogger(CartService.class);
    
    @Autowired
    private ProductRepository productRepository;
    
    public CartValidationResult validateCart(Cart cart) {
        logger.debug("Validating cart with {} items", cart.getItems().size());
        
        CartValidationResult result = new CartValidationResult(true);
        BigDecimal subtotal = BigDecimal.ZERO;
        int totalItems = 0;
        
        if (cart.getItems().isEmpty()) {
            result.addError("Cart cannot be empty");
            return result;
        }
        
        for (CartItem item : cart.getItems()) {
            // Validate product exists
            Optional<Product> productOpt = productRepository.findById(item.getProductId());
            if (productOpt.isEmpty()) {
                result.addError("Product with ID " + item.getProductId() + " not found");
                continue;
            }
            
            Product product = productOpt.get();
            
            // Validate stock availability
            if (product.getStockQuantity() < item.getQuantity()) {
                if (product.getStockQuantity() == 0) {
                    result.addError("Product '" + product.getName() + "' is out of stock");
                } else {
                    result.addError("Only " + product.getStockQuantity() + 
                                  " units of '" + product.getName() + "' available, but " + 
                                  item.getQuantity() + " requested");
                }
                continue;
            }
            
            // Validate price matches current product price
            if (product.getPrice().compareTo(item.getUnitPrice()) != 0) {
                result.addWarning("Price for '" + product.getName() + 
                                "' has changed from $" + item.getUnitPrice() + 
                                " to $" + product.getPrice());
                // Update the item price to current price
                item.setUnitPrice(product.getPrice());
            }
            
            // Validate quantity is positive
            if (item.getQuantity() <= 0) {
                result.addError("Quantity for '" + product.getName() + "' must be greater than 0");
                continue;
            }
            
            // Add to totals
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(itemTotal);
            totalItems += item.getQuantity();
            
            // Low stock warning
            if (product.getStockQuantity() <= 10 && product.getStockQuantity() >= item.getQuantity()) {
                result.addWarning("Only " + product.getStockQuantity() + 
                                " units of '" + product.getName() + "' remaining");
            }
        }
        
        result.setSubtotal(subtotal);
        result.setTotalItems(totalItems);
        
        logger.debug("Cart validation completed. Valid: {}, Errors: {}, Warnings: {}", 
                    result.isValid(), result.getErrors().size(), result.getWarnings().size());
        
        return result;
    }
    
    public ShippingCalculation calculateShipping(ShippingRequest request) {
        logger.debug("Calculating shipping for cart with {} items to {}", 
                    request.getCart().getItems().size(), 
                    request.getShippingAddress().getCountry());
        
        // First validate the cart
        CartValidationResult validation = validateCart(request.getCart());
        if (!validation.isValid()) {
            return ShippingCalculation.error("Cart validation failed: " + 
                                           String.join(", ", validation.getErrors()));
        }
        
        Address address = request.getShippingAddress();
        BigDecimal subtotal = validation.getSubtotal();
        
        // Simple shipping calculation logic
        BigDecimal shippingCost = calculateShippingCost(subtotal, address);
        String shippingMethod = determineShippingMethod(subtotal, address);
        int estimatedDays = calculateEstimatedDays(address);
        
        ShippingCalculation calculation = ShippingCalculation.success(
            shippingCost, shippingMethod, estimatedDays);
        
        // Add notes based on shipping rules
        if (subtotal.compareTo(new BigDecimal("100")) >= 0) {
            calculation.addNote("Free shipping applied for orders over $100");
        }
        
        if ("US".equalsIgnoreCase(address.getCountry())) {
            calculation.addNote("Domestic shipping within the United States");
        } else {
            calculation.addNote("International shipping - additional customs fees may apply");
        }
        
        logger.debug("Shipping calculation completed. Cost: ${}, Method: {}, Days: {}", 
                    shippingCost, shippingMethod, estimatedDays);
        
        return calculation;
    }
    
    private BigDecimal calculateShippingCost(BigDecimal subtotal, Address address) {
        // Free shipping for orders over $100
        if (subtotal.compareTo(new BigDecimal("100")) >= 0) {
            return BigDecimal.ZERO;
        }
        
        // Base shipping cost
        BigDecimal baseCost = new BigDecimal("9.99");
        
        // International shipping surcharge
        if (!"US".equalsIgnoreCase(address.getCountry())) {
            baseCost = baseCost.add(new BigDecimal("15.00"));
        }
        
        // Heavy order surcharge (over $500 subtotal)
        if (subtotal.compareTo(new BigDecimal("500")) >= 0) {
            baseCost = baseCost.add(new BigDecimal("5.00"));
        }
        
        return baseCost;
    }
    
    private String determineShippingMethod(BigDecimal subtotal, Address address) {
        if (subtotal.compareTo(new BigDecimal("100")) >= 0) {
            return "Free Standard Shipping";
        } else if ("US".equalsIgnoreCase(address.getCountry())) {
            return "Standard Shipping";
        } else {
            return "International Shipping";
        }
    }
    
    private int calculateEstimatedDays(Address address) {
        if ("US".equalsIgnoreCase(address.getCountry())) {
            return 3; // 3-5 business days for domestic
        } else {
            return 7; // 7-14 business days for international
        }
    }
}