package com.acp.ecommerce.acp.handlers;

import com.acp.ecommerce.acp.ActionHandler;
import com.acp.ecommerce.acp.ActionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

@Component
public class LogTransactionActionHandler implements ActionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(LogTransactionActionHandler.class);
    
    @Override
    public ActionResult execute(Map<String, Object> context) {
        logger.debug("Executing log_transaction action");
        
        try {
            String orderId = (String) context.get("order_id");
            String paymentSessionId = (String) context.get("payment_session_id");
            Object totalAmount = context.get("total_amount");
            
            // Log the transaction details
            logger.info("TRANSACTION LOG - Order: {}, Payment Session: {}, Amount: {}, Timestamp: {}", 
                       orderId, paymentSessionId, totalAmount, LocalDateTime.now());
            
            ActionResult result = ActionResult.success("Transaction logged successfully");
            result.addData("logged_at", LocalDateTime.now().toString());
            result.addData("transaction_id", "txn_" + System.currentTimeMillis());
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error logging transaction", e);
            return ActionResult.failure("Internal error logging transaction: " + e.getMessage(), 
                                      "TRANSACTION_LOG_ERROR");
        }
    }
    
    @Override
    public String getActionName() {
        return "log_transaction";
    }
    
    @Override
    public boolean validateContext(Map<String, Object> context) {
        return true; // This action can work with any context
    }
    
    @Override
    public String getDescription() {
        return "Logs transaction details for audit and monitoring purposes";
    }
}