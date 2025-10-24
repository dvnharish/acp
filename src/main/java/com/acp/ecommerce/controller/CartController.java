package com.acp.ecommerce.controller;

import com.acp.ecommerce.dto.*;
import com.acp.ecommerce.service.CartService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/cart")
@CrossOrigin(origins = "http://localhost:3000")
@Validated
public class CartController {
    
    private static final Logger logger = LoggerFactory.getLogger(CartController.class);
    
    @Autowired
    private CartService cartService;
    
    @PostMapping("/validate")
    public ResponseEntity<CartValidationResult> validateCart(@Valid @RequestBody Cart cart) {
        logger.info("POST /cart/validate - validating cart with {} items", cart.getItems().size());
        
        try {
            CartValidationResult result = cartService.validateCart(cart);
            
            if (result.isValid()) {
                logger.info("Cart validation successful. Subtotal: ${}, Items: {}", 
                           result.getSubtotal(), result.getTotalItems());
                return ResponseEntity.ok(result);
            } else {
                logger.warn("Cart validation failed with {} errors", result.getErrors().size());
                return ResponseEntity.badRequest().body(result);
            }
            
        } catch (Exception e) {
            logger.error("Error validating cart", e);
            CartValidationResult errorResult = new CartValidationResult(false);
            errorResult.addError("Internal server error during cart validation");
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }
    
    @PostMapping("/calculate-shipping")
    public ResponseEntity<ShippingCalculation> calculateShipping(
            @Valid @RequestBody ShippingRequest request) {
        
        logger.info("POST /cart/calculate-shipping - calculating shipping to {}", 
                   request.getShippingAddress().getCountry());
        
        try {
            ShippingCalculation calculation = cartService.calculateShipping(request);
            
            if (calculation.isSuccess()) {
                logger.info("Shipping calculation successful. Cost: ${}, Method: {}", 
                           calculation.getShippingCost(), calculation.getShippingMethod());
                return ResponseEntity.ok(calculation);
            } else {
                logger.warn("Shipping calculation failed: {}", calculation.getErrorMessage());
                return ResponseEntity.badRequest().body(calculation);
            }
            
        } catch (Exception e) {
            logger.error("Error calculating shipping", e);
            ShippingCalculation errorResult = ShippingCalculation.error(
                "Internal server error during shipping calculation");
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }
}