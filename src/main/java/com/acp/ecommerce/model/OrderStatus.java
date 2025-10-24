package com.acp.ecommerce.model;

public enum OrderStatus {
    PENDING("Order is pending payment"),
    PAYMENT_PROCESSING("Payment is being processed"),
    PAYMENT_FAILED("Payment failed"),
    CONFIRMED("Order confirmed and payment successful"),
    PROCESSING("Order is being processed"),
    SHIPPED("Order has been shipped"),
    DELIVERED("Order has been delivered"),
    CANCELLED("Order has been cancelled"),
    REFUNDED("Order has been refunded");
    
    private final String description;
    
    OrderStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public boolean isCompleted() {
        return this == DELIVERED || this == CANCELLED || this == REFUNDED;
    }
    
    public boolean isActive() {
        return this == CONFIRMED || this == PROCESSING || this == SHIPPED;
    }
    
    public boolean isFailed() {
        return this == PAYMENT_FAILED || this == CANCELLED;
    }
}