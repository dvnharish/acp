package com.acp.ecommerce.dto;

import com.acp.ecommerce.model.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CheckoutRequest {
    
    @Valid
    @NotNull(message = "Cart is required")
    private Cart cart;
    
    @Valid
    @NotNull(message = "Shipping address is required")
    private Address shippingAddress;
    
    @Email(message = "Valid email is required")
    @NotBlank(message = "Customer email is required")
    private String customerEmail;
    
    private String discountCode;
    private String specialInstructions;
    private String preferredPaymentMethod;
    private String sessionId;
    
    // Constructors
    public CheckoutRequest() {}
    
    public CheckoutRequest(Cart cart, Address shippingAddress, String customerEmail) {
        this.cart = cart;
        this.shippingAddress = shippingAddress;
        this.customerEmail = customerEmail;
    }
    
    // Getters and Setters
    public Cart getCart() { return cart; }
    public void setCart(Cart cart) { this.cart = cart; }
    
    public Address getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(Address shippingAddress) { this.shippingAddress = shippingAddress; }
    
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    
    public String getDiscountCode() { return discountCode; }
    public void setDiscountCode(String discountCode) { this.discountCode = discountCode; }
    
    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }
    
    public String getPreferredPaymentMethod() { return preferredPaymentMethod; }
    public void setPreferredPaymentMethod(String preferredPaymentMethod) { this.preferredPaymentMethod = preferredPaymentMethod; }
    
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}