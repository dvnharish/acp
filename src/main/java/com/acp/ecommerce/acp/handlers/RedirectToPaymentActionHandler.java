package com.acp.ecommerce.acp.handlers;

import com.acp.ecommerce.acp.ActionHandler;
import com.acp.ecommerce.acp.ActionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Action handler for preparing payment redirect information.
 */
@Component
public class RedirectToPaymentActionHandler implements ActionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(RedirectToPaymentActionHandler.class);
    
    @Override
    public ActionResult execute(Map<String, Object> context) {
        logger.debug("Executing redirect_to_payment action");
        
        try {
            String paymentUrl = (String) context.get("payment_url");
            String paymentSessionId = (String) context.get("payment_session_id");
            String orderId = (String) context.get("order_id");
            
            if (paymentUrl == null) {
                return ActionResult.failure("Payment URL not found in context", "PAYMENT_URL_MISSING");
            }
            
            if (paymentSessionId == null) {
                return ActionResult.failure("Payment session ID not found in context", "PAYMENT_SESSION_ID_MISSING");
            }
            
            // Prepare redirect information
            String successUrl = "http://localhost:3000/checkout/success?session_id=" + paymentSessionId;
            String cancelUrl = "http://localhost:3000/checkout/cancel?session_id=" + paymentSessionId;
            
            logger.info("Prepared payment redirect for order {} to URL: {}", orderId, paymentUrl);
            
            ActionResult result = ActionResult.success("Payment redirect prepared successfully");
            result.addData("payment_url", paymentUrl);
            result.addData("success_url", successUrl);
            result.addData("cancel_url", cancelUrl);
            result.addData("redirect_method", "GET");
            result.addData("redirect_ready", true);
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error preparing payment redirect", e);
            return ActionResult.failure("Internal error preparing payment redirect: " + e.getMessage(), 
                                      "PAYMENT_REDIRECT_ERROR");
        }
    }
    
    @Override
    public String getActionName() {
        return "redirect_to_payment";
    }
    
    @Override
    public boolean validateContext(Map<String, Object> context) {
        return context.containsKey("payment_url") && context.get("payment_url") instanceof String &&
               context.containsKey("payment_session_id") && context.get("payment_session_id") instanceof String;
    }
    
    @Override
    public String getDescription() {
        return "Prepares payment redirect information including success and cancel URLs";
    }
}