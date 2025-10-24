package com.acp.ecommerce.acp.handlers;

import com.acp.ecommerce.acp.ActionHandler;
import com.acp.ecommerce.acp.ActionResult;
import com.acp.ecommerce.dto.Cart;
import com.acp.ecommerce.dto.ShippingCalculation;
import com.acp.ecommerce.dto.ShippingRequest;
import com.acp.ecommerce.model.Address;
import com.acp.ecommerce.service.CartService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Action handler for calculating order totals including shipping.
 */
@Component
public class CalculateTotalsActionHandler implements ActionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(CalculateTotalsActionHandler.class);
    
    @Autowired
    private CartService cartService;
    
    @Override
    public ActionResult execute(Map<String, Object> context) {
        logger.debug("Executing calculate_totals action");
        
        try {
            Cart cart = (Cart) context.get("cart");
            Address shippingAddress = (Address) context.get("shipping_address");
            
            if (cart == null) {
                return ActionResult.failure("Cart not found in context", "CART_MISSING");
            }
            
            if (shippingAddress == null) {
                return ActionResult.failure("Shipping address not found in context", "SHIPPING_ADDRESS_MISSING");
            }
            
            // Calculate shipping
            ShippingRequest shippingRequest = new ShippingRequest(cart, shippingAddress);
            ShippingCalculation shippingCalc = cartService.calculateShipping(shippingRequest);
            
            if (!shippingCalc.isSuccess()) {
                return ActionResult.failure("Shipping calculation failed: " + shippingCalc.getErrorMessage(), 
                                          "SHIPPING_CALCULATION_FAILED");
            }
            
            // Get subtotal from previous validation or calculate it
            BigDecimal subtotal = (BigDecimal) context.get("subtotal");
            if (subtotal == null) {
                subtotal = cart.getSubtotal();
            }
            
            // Calculate final totals
            BigDecimal shippingCost = shippingCalc.getShippingCost();
            BigDecimal totalAmount = subtotal.add(shippingCost);
            
            logger.info("Totals calculated - Subtotal: ${}, Shipping: ${}, Total: ${}", 
                       subtotal, shippingCost, totalAmount);
            
            // Update cart with shipping information
            cart.setShippingCost(shippingCost);
            cart.setTotalAmount(totalAmount);
            
            ActionResult result = ActionResult.success("Order totals calculated successfully");
            result.addData("subtotal", subtotal);
            result.addData("shipping_cost", shippingCost);
            result.addData("total_amount", totalAmount);
            result.addData("shipping_calculation", shippingCalc);
            result.addData("cart", cart); // Updated cart with totals
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error during totals calculation", e);
            return ActionResult.failure("Internal error during totals calculation: " + e.getMessage(), 
                                      "TOTALS_CALCULATION_ERROR");
        }
    }
    
    @Override
    public String getActionName() {
        return "calculate_totals";
    }
    
    @Override
    public boolean validateContext(Map<String, Object> context) {
        return context.containsKey("cart") && context.get("cart") instanceof Cart &&
               context.containsKey("shipping_address") && context.get("shipping_address") instanceof Address;
    }
    
    @Override
    public String getDescription() {
        return "Calculates order totals including subtotal, shipping costs, taxes, and final amount";
    }
}