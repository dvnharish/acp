package com.acp.ecommerce.service;

import com.acp.ecommerce.acp.ACPProtocolEngine;
import com.acp.ecommerce.acp.ProtocolExecutionResult;
import com.acp.ecommerce.dto.CheckoutRequest;
import com.acp.ecommerce.dto.CheckoutResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Intelligent checkout agent that orchestrates the checkout process using ACP protocol.
 */
@Service
public class ACPCheckoutAgent {
    
    private static final Logger logger = LoggerFactory.getLogger(ACPCheckoutAgent.class);
    
    @Autowired
    private ACPProtocolEngine protocolEngine;
    
    /**
     * Process a checkout request using the ACP protocol.
     */
    public CheckoutResponse processCheckout(CheckoutRequest request) {
        logger.info("ACP Checkout Agent: Processing checkout for customer {}", request.getCustomerEmail());
        
        try {
            // Build execution context from the request
            Map<String, Object> context = buildCheckoutContext(request);
            
            // Log the context for debugging
            logger.debug("Built checkout context with keys: {}", context.keySet());
            
            // Execute the start_checkout intent using ACP protocol
            ProtocolExecutionResult result = protocolEngine.executeIntent("start_checkout", context);
            
            if (result.isSuccess()) {
                logger.info("ACP Protocol execution successful for checkout. Executed {} actions in {}ms", 
                           result.getActionResults().size(), result.getTotalExecutionTimeMs());
                
                // Extract results from the protocol execution
                return buildSuccessResponse(result, context);
                
            } else {
                logger.error("ACP Protocol execution failed: {}", result.getMessage());
                
                String errorCode = result.getFailedAction() != null ? 
                    "ACP_ACTION_FAILED_" + result.getFailedAction().toUpperCase() : 
                    "ACP_PROTOCOL_FAILED";
                
                return CheckoutResponse.failure(result.getMessage(), errorCode);
            }
            
        } catch (Exception e) {
            logger.error("Unexpected error during ACP checkout processing", e);
            return CheckoutResponse.failure("Internal checkout processing error: " + e.getMessage(), 
                                          "CHECKOUT_PROCESSING_ERROR");
        }
    }
    
    /**
     * Build the execution context for the ACP protocol from the checkout request.
     */
    private Map<String, Object> buildCheckoutContext(CheckoutRequest request) {
        Map<String, Object> context = new HashMap<>();
        
        // Core checkout data
        context.put("cart", request.getCart());
        context.put("shipping_address", request.getShippingAddress());
        context.put("customer_email", request.getCustomerEmail());
        
        // Optional data
        if (request.getDiscountCode() != null && !request.getDiscountCode().trim().isEmpty()) {
            context.put("discount_code", request.getDiscountCode());
        }
        
        if (request.getSpecialInstructions() != null && !request.getSpecialInstructions().trim().isEmpty()) {
            context.put("special_instructions", request.getSpecialInstructions());
        }
        
        if (request.getPreferredPaymentMethod() != null && !request.getPreferredPaymentMethod().trim().isEmpty()) {
            context.put("preferred_payment_method", request.getPreferredPaymentMethod());
        }
        
        // Generate session and order IDs
        String sessionId = request.getSessionId() != null ? request.getSessionId() : UUID.randomUUID().toString();
        String orderId = "ORDER-" + System.currentTimeMillis() + "-" + sessionId.substring(0, 8);
        
        context.put("session_id", sessionId);
        context.put("order_id", orderId);
        context.put("checkout_timestamp", System.currentTimeMillis());
        
        // Add metadata for tracking
        context.put("agent_version", "1.0");
        context.put("protocol_version", protocolEngine.getProtocol().getVersion());
        
        logger.debug("Built context for order {} with session {}", orderId, sessionId);
        
        return context;
    }
    
    /**
     * Build a successful checkout response from the protocol execution result.
     */
    private CheckoutResponse buildSuccessResponse(ProtocolExecutionResult result, Map<String, Object> context) {
        // Extract data from the final context
        Map<String, Object> finalContext = result.getFinalContext();
        
        String orderId = (String) finalContext.get("order_id");
        String paymentSessionId = (String) finalContext.get("payment_session_id");
        String paymentUrl = (String) finalContext.get("payment_url");
        BigDecimal totalAmount = (BigDecimal) finalContext.get("total_amount");
        
        // Create success response
        CheckoutResponse response = CheckoutResponse.success(orderId, paymentSessionId, paymentUrl, totalAmount);
        
        // Add any warnings from the protocol execution
        result.getActionResults().forEach(actionResult -> {
            if (actionResult.hasData("warnings")) {
                @SuppressWarnings("unchecked")
                java.util.List<String> warnings = (java.util.List<String>) actionResult.getData("warnings");
                warnings.forEach(response::addWarning);
            }
        });
        
        // Add execution metadata
        response.setMessage("Checkout processed successfully by ACP agent in " + 
                          result.getTotalExecutionTimeMs() + "ms");
        
        logger.info("Built successful checkout response for order {} with payment session {}", 
                   orderId, paymentSessionId);
        
        return response;
    }
    
    /**
     * Handle webhook events using the ACP protocol.
     */
    public void handleWebhookEvent(String eventType, Map<String, Object> eventData) {
        logger.info("ACP Checkout Agent: Handling webhook event type: {}", eventType);
        
        try {
            String intentName = mapEventTypeToIntent(eventType);
            if (intentName == null) {
                logger.warn("No intent mapping found for event type: {}", eventType);
                return;
            }
            
            // Build context from webhook event data
            Map<String, Object> context = new HashMap<>(eventData);
            context.put("event_type", eventType);
            context.put("event_timestamp", System.currentTimeMillis());
            
            // Execute the appropriate intent
            ProtocolExecutionResult result = protocolEngine.executeIntent(intentName, context);
            
            if (result.isSuccess()) {
                logger.info("Webhook event {} processed successfully using intent {} in {}ms", 
                           eventType, intentName, result.getTotalExecutionTimeMs());
            } else {
                logger.error("Failed to process webhook event {} using intent {}: {}", 
                           eventType, intentName, result.getMessage());
            }
            
        } catch (Exception e) {
            logger.error("Error processing webhook event: " + eventType, e);
        }
    }
    
    /**
     * Map webhook event types to ACP protocol intents.
     */
    private String mapEventTypeToIntent(String eventType) {
        switch (eventType.toLowerCase()) {
            case "payment.succeeded":
            case "payment_success":
                return "payment_success";
            case "payment.failed":
            case "payment_failed":
                return "payment_failure";
            case "payment.canceled":
            case "payment_canceled":
                return "payment_failure";
            default:
                return null;
        }
    }
    
    /**
     * Get the current protocol information.
     */
    public Map<String, Object> getProtocolInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("protocol_name", protocolEngine.getProtocol().getName());
        info.put("protocol_version", protocolEngine.getProtocol().getVersion());
        info.put("available_intents", protocolEngine.getProtocol().getIntents().stream()
            .map(intent -> intent.getName()).toList());
        info.put("protocol_validation_errors", protocolEngine.validateProtocol());
        return info;
    }
}