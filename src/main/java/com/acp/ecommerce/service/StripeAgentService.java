package com.acp.ecommerce.service;

import com.acp.ecommerce.dto.CheckoutRequest;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.PaymentIntent;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.PaymentIntentCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Real Stripe Agent Service demonstrating how Stripe's intelligent features work.
 * This shows the difference between our custom ACP and Stripe's built-in intelligence.
 */
@Service
public class StripeAgentService {
    
    private static final Logger logger = LoggerFactory.getLogger(StripeAgentService.class);
    
    @Value("${payment.stripe.api.key:sk_test_your_stripe_key_here}")
    private String stripeSecretKey;
    
    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecretKey;
        logger.info("Stripe Agent Service initialized with API key: {}...", 
                   stripeSecretKey.substring(0, 12));
    }
    
    /**
     * Create an intelligent PaymentIntent using Stripe's built-in agent-like features.
     * This demonstrates how Stripe handles intelligent payment processing.
     */
    public PaymentIntent createIntelligentPaymentIntent(CheckoutRequest request) throws StripeException {
        logger.info("Creating intelligent PaymentIntent for customer: {}", request.getCustomerEmail());
        
        // Get or create customer (Stripe tracks customer behavior for intelligence)
        Customer customer = getOrCreateCustomer(request);
        
        // Calculate amount in cents
        long amountInCents = request.getCart().getTotalAmount()
            .multiply(new BigDecimal("100"))
            .longValue();
        
        // Stripe's intelligent PaymentIntent creation
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
            .setAmount(amountInCents)
            .setCurrency("usd")
            .setCustomer(customer.getId())
            
            // STRIPE'S INTELLIGENT FEATURES:
            
            // 1. Automatic Payment Methods - Stripe's ML selects optimal methods
            .setAutomaticPaymentMethods(
                PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                    .setEnabled(true)
                    .build()
            )
            
            // 2. Enhanced metadata for Stripe's ML models
            .putMetadata("checkout_type", "ecommerce")
            .putMetadata("customer_segment", determineCustomerSegment(request))
            .putMetadata("risk_level", calculateRiskLevel(request))
            .putMetadata("cart_value", request.getCart().getTotalAmount().toString())
            .putMetadata("item_count", String.valueOf(request.getCart().getTotalItemCount()))
            
            // 3. Shipping information for fraud detection
            .setShipping(
                PaymentIntentCreateParams.Shipping.builder()
                    .setName(request.getCustomerEmail()) // Would be actual name
                    .setAddress(
                        PaymentIntentCreateParams.Shipping.Address.builder()
                            .setLine1(request.getShippingAddress().getStreetAddress())
                            .setCity(request.getShippingAddress().getCity())
                            .setState(request.getShippingAddress().getStateProvince())
                            .setPostalCode(request.getShippingAddress().getPostalCode())
                            .setCountry(request.getShippingAddress().getCountry())
                            .build()
                    )
                    .build()
            )
            
            // 4. Receipt email for customer communication
            .setReceiptEmail(request.getCustomerEmail())
            
            // 5. Description for better fraud detection
            .setDescription("Ecommerce purchase - " + request.getCart().getItems().size() + " items")
            
            .build();
        
        PaymentIntent paymentIntent = PaymentIntent.create(params);
        
        logger.info("Created intelligent PaymentIntent: {} with Stripe's ML-powered features", 
                   paymentIntent.getId());
        
        return paymentIntent;
    }
    
    /**
     * Get or create customer in Stripe.
     * Stripe uses customer history for intelligent decision making.
     */
    private Customer getOrCreateCustomer(CheckoutRequest request) throws StripeException {
        try {
            // Try to find existing customer
            Map<String, Object> params = new HashMap<>();
            params.put("email", request.getCustomerEmail());
            
            // In a real implementation, you'd search for existing customers
            // For this demo, we'll create a new one each time
            
            CustomerCreateParams customerParams = CustomerCreateParams.builder()
                .setEmail(request.getCustomerEmail())
                .setName("Demo Customer") // Would be actual name
                .setDescription("Customer created via ACP checkout")
                
                // Enhanced customer data for Stripe's ML
                .putMetadata("signup_source", "acp_checkout")
                .putMetadata("customer_type", "ecommerce")
                
                // Shipping address for fraud detection
                .setShipping(
                    CustomerCreateParams.Shipping.builder()
                        .setName("Demo Customer")
                        .setAddress(
                            CustomerCreateParams.Shipping.Address.builder()
                                .setLine1(request.getShippingAddress().getStreetAddress())
                                .setCity(request.getShippingAddress().getCity())
                                .setState(request.getShippingAddress().getStateProvince())
                                .setPostalCode(request.getShippingAddress().getPostalCode())
                                .setCountry(request.getShippingAddress().getCountry())
                                .build()
                        )
                        .build()
                )
                .build();
            
            Customer customer = Customer.create(customerParams);
            logger.info("Created new Stripe customer: {}", customer.getId());
            
            return customer;
            
        } catch (StripeException e) {
            logger.error("Error creating Stripe customer", e);
            throw e;
        }
    }
    
    /**
     * Determine customer segment for Stripe's ML models.
     * This is where you'd implement business logic to categorize customers.
     */
    private String determineCustomerSegment(CheckoutRequest request) {
        BigDecimal cartValue = request.getCart().getTotalAmount();
        
        if (cartValue.compareTo(new BigDecimal("500")) >= 0) {
            return "high_value";
        } else if (cartValue.compareTo(new BigDecimal("100")) >= 0) {
            return "medium_value";
        } else {
            return "low_value";
        }
    }
    
    /**
     * Calculate risk level for enhanced fraud detection.
     * Stripe's ML uses this along with its own signals.
     */
    private String calculateRiskLevel(CheckoutRequest request) {
        // Simple risk calculation based on cart value and shipping
        BigDecimal cartValue = request.getCart().getTotalAmount();
        String country = request.getShippingAddress().getCountry();
        
        if (cartValue.compareTo(new BigDecimal("1000")) >= 0) {
            return "high";
        } else if (!country.equalsIgnoreCase("US")) {
            return "medium";
        } else {
            return "low";
        }
    }
    
    /**
     * Retrieve PaymentIntent with Stripe's intelligent updates.
     */
    public PaymentIntent getPaymentIntent(String paymentIntentId) throws StripeException {
        return PaymentIntent.retrieve(paymentIntentId);
    }
    
    /**
     * Confirm PaymentIntent with Stripe's intelligent processing.
     */
    public PaymentIntent confirmPaymentIntent(String paymentIntentId, String paymentMethodId) throws StripeException {
        PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);
        
        PaymentIntentCreateParams.ConfirmationMethod confirmationMethod = 
            PaymentIntentCreateParams.ConfirmationMethod.AUTOMATIC;
        
        // Stripe automatically handles:
        // - 3D Secure authentication when needed
        // - Fraud detection and prevention
        // - Payment method optimization
        // - Retry logic for failed payments
        
        Map<String, Object> params = new HashMap<>();
        params.put("payment_method", paymentMethodId);
        
        return paymentIntent.confirm(params);
    }
}