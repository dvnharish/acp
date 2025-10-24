package com.acp.ecommerce.controller;

import com.acp.ecommerce.dto.CheckoutRequest;
import com.acp.ecommerce.dto.CheckoutResponse;
import com.acp.ecommerce.service.ACPCheckoutAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/checkout")
@CrossOrigin(origins = "http://localhost:3000")
@Validated
public class CheckoutController {
    
    private static final Logger logger = LoggerFactory.getLogger(CheckoutController.class);
    
    @Autowired
    private ACPCheckoutAgent checkoutAgent;
    
    @PostMapping
    public ResponseEntity<CheckoutResponse> initiateCheckout(@Valid @RequestBody CheckoutRequest request) {
        logger.info("POST /checkout - Initiating checkout for customer: {}", request.getCustomerEmail());
        
        try {
            CheckoutResponse response = checkoutAgent.processCheckout(request);
            
            if (response.isSuccess()) {
                logger.info("Checkout successful - Order: {}, Payment Session: {}", 
                           response.getOrderId(), response.getPaymentSessionId());
                return ResponseEntity.ok(response);
            } else {
                logger.warn("Checkout failed - Error: {} (Code: {})", 
                           response.getMessage(), response.getErrorCode());
                return ResponseEntity.badRequest().body(response);
            }
            
        } catch (Exception e) {
            logger.error("Unexpected error during checkout", e);
            CheckoutResponse errorResponse = CheckoutResponse.failure(
                "Internal server error during checkout", "CHECKOUT_INTERNAL_ERROR");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
    
    @PostMapping("/webhook")
    public ResponseEntity<Void> handleWebhook(@RequestBody Map<String, Object> webhookData,
                                             @RequestHeader(value = "X-Event-Type", required = false) String eventType) {
        
        // Extract event type from header or payload
        if (eventType == null) {
            eventType = (String) webhookData.get("type");
        }
        
        logger.info("POST /checkout/webhook - Received webhook event: {}", eventType);
        
        try {
            checkoutAgent.handleWebhookEvent(eventType, webhookData);
            logger.info("Webhook event {} processed successfully", eventType);
            return ResponseEntity.ok().build();
            
        } catch (Exception e) {
            logger.error("Error processing webhook event: " + eventType, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/status/{orderId}")
    public ResponseEntity<Map<String, Object>> getOrderStatus(@PathVariable String orderId) {
        logger.info("GET /checkout/status/{} - Retrieving order status", orderId);
        
        try {
            // This would typically query the order service
            // For now, return a placeholder response
            Map<String, Object> status = Map.of(
                "orderId", orderId,
                "status", "PENDING",
                "message", "Order status retrieval not yet implemented"
            );
            
            return ResponseEntity.ok(status);
            
        } catch (Exception e) {
            logger.error("Error retrieving order status for: " + orderId, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/protocol-info")
    public ResponseEntity<Map<String, Object>> getProtocolInfo() {
        logger.info("GET /checkout/protocol-info - Retrieving ACP protocol information");
        
        try {
            Map<String, Object> protocolInfo = checkoutAgent.getProtocolInfo();
            return ResponseEntity.ok(protocolInfo);
            
        } catch (Exception e) {
            logger.error("Error retrieving protocol information", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}