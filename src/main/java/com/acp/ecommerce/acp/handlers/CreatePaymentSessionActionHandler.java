package com.acp.ecommerce.acp.handlers;

import com.acp.ecommerce.acp.ActionHandler;
import com.acp.ecommerce.acp.ActionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * Action handler for creating payment sessions.
 * This is a placeholder implementation that will be enhanced with actual payment gateway integration.
 */
@Component
public class CreatePaymentSessionActionHandler implements ActionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(CreatePaymentSessionActionHandler.class);
    
    @Override
    public ActionResult execute(Map<String, Object> context) {
        logger.debug("Executing create_payment_session action");
        
        try {
            BigDecimal totalAmount = (BigDecimal) context.get("total_amount");
            String orderId = (String) context.get("order_id");
            String customerEmail = (String) context.get("customer_email");
            
            if (totalAmount == null) {
                return ActionResult.failure("Total amount not found in context", "TOTAL_AMOUNT_MISSING");
            }
            
            if (orderId == null) {
                return ActionResult.failure("Order ID not found in context", "ORDER_ID_MISSING");
            }
            
            // Generate payment session ID
            String paymentSessionId = "ps_" + UUID.randomUUID().toString().replace("-", "");
            
            // For now, create a mock payment URL
            // In a real implementation, this would integrate with Stripe or other payment gateways
            String paymentUrl = "http://localhost:8080/api/payment/session/" + paymentSessionId;
            
            logger.info("Created payment session {} for order {} with amount ${}", 
                       paymentSessionId, orderId, totalAmount);
            
            ActionResult result = ActionResult.success("Payment session created successfully");
            result.addData("payment_session_id", paymentSessionId);
            result.addData("payment_url", paymentUrl);
            result.addData("payment_amount", totalAmount);
            result.addData("payment_currency", "USD");
            result.addData("payment_method", "card"); // Default payment method
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error creating payment session", e);
            return ActionResult.failure("Internal error creating payment session: " + e.getMessage(), 
                                      "PAYMENT_SESSION_ERROR");
        }
    }
    
    @Override
    public String getActionName() {
        return "create_payment_session";
    }
    
    @Override
    public boolean validateContext(Map<String, Object> context) {
        return context.containsKey("total_amount") && context.get("total_amount") instanceof BigDecimal &&
               context.containsKey("order_id") && context.get("order_id") instanceof String;
    }
    
    @Override
    public String getDescription() {
        return "Creates a payment session with the configured payment gateway";
    }
}