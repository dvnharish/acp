package com.acp.ecommerce.acp.handlers;

import com.acp.ecommerce.acp.ActionHandler;
import com.acp.ecommerce.acp.ActionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SendConfirmationEmailActionHandler implements ActionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(SendConfirmationEmailActionHandler.class);
    
    @Override
    public ActionResult execute(Map<String, Object> context) {
        logger.debug("Executing send_confirmation_email action");
        
        try {
            String customerEmail = (String) context.get("customer_email");
            String orderId = (String) context.get("order_id");
            
            if (customerEmail == null) {
                return ActionResult.failure("Customer email not found in context", "CUSTOMER_EMAIL_MISSING");
            }
            
            // Simulate sending confirmation email
            logger.info("SENDING CONFIRMATION EMAIL - To: {}, Order: {}", customerEmail, orderId);
            logger.info("Email Content: Your order {} has been confirmed and is being processed.", orderId);
            
            ActionResult result = ActionResult.success("Confirmation email sent successfully");
            result.addData("email_sent_to", customerEmail);
            result.addData("email_type", "order_confirmation");
            result.addData("sent_at", System.currentTimeMillis());
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error sending confirmation email", e);
            return ActionResult.failure("Internal error sending confirmation email: " + e.getMessage(), 
                                      "EMAIL_SEND_ERROR");
        }
    }
    
    @Override
    public String getActionName() {
        return "send_confirmation_email";
    }
    
    @Override
    public boolean validateContext(Map<String, Object> context) {
        return context.containsKey("customer_email") && context.get("customer_email") instanceof String;
    }
    
    @Override
    public String getDescription() {
        return "Sends order confirmation email to the customer";
    }
}