package com.acp.ecommerce.acp.handlers;

import com.acp.ecommerce.acp.ActionHandler;
import com.acp.ecommerce.acp.ActionResult;
import com.acp.ecommerce.dto.Cart;
import com.acp.ecommerce.dto.CartValidationResult;
import com.acp.ecommerce.service.CartService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Action handler for validating cart contents during checkout.
 */
@Component
public class ValidateCartActionHandler implements ActionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(ValidateCartActionHandler.class);
    
    @Autowired
    private CartService cartService;
    
    @Override
    public ActionResult execute(Map<String, Object> context) {
        logger.debug("Executing validate_cart action");
        
        try {
            Cart cart = (Cart) context.get("cart");
            if (cart == null) {
                return ActionResult.failure("Cart not found in context", "CART_MISSING");
            }
            
            CartValidationResult validation = cartService.validateCart(cart);
            
            if (validation.isValid()) {
                logger.info("Cart validation successful. Subtotal: ${}, Items: {}", 
                           validation.getSubtotal(), validation.getTotalItems());
                
                // Add validation results to context for next actions
                ActionResult result = ActionResult.success("Cart validation completed successfully");
                result.addData("cart_validation", validation);
                result.addData("subtotal", validation.getSubtotal());
                result.addData("total_items", validation.getTotalItems());
                
                if (validation.hasWarnings()) {
                    result.addData("cart_warnings", validation.getWarnings());
                    logger.info("Cart validation completed with {} warnings", validation.getWarnings().size());
                }
                
                return result;
                
            } else {
                logger.warn("Cart validation failed with {} errors", validation.getErrors().size());
                return ActionResult.failure("Cart validation failed: " + 
                                          String.join(", ", validation.getErrors()), 
                                          "CART_VALIDATION_FAILED");
            }
            
        } catch (Exception e) {
            logger.error("Error during cart validation", e);
            return ActionResult.failure("Internal error during cart validation: " + e.getMessage(), 
                                      "CART_VALIDATION_ERROR");
        }
    }
    
    @Override
    public String getActionName() {
        return "validate_cart";
    }
    
    @Override
    public boolean validateContext(Map<String, Object> context) {
        return context.containsKey("cart") && context.get("cart") instanceof Cart;
    }
    
    @Override
    public String getDescription() {
        return "Validates cart contents including product availability, pricing, and quantities";
    }
}