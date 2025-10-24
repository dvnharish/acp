package com.acp.ecommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CheckoutResponse {
    
    private boolean success;
    private String message;
    private String orderId;
    private String paymentSessionId;
    private String paymentUrl;
    private BigDecimal totalAmount;
    private String orderStatus;
    private LocalDateTime createdAt;
    private List<String> warnings = new ArrayList<>();
    private String errorCode;
    
    // Constructors
    public CheckoutResponse() {
        this.createdAt = LocalDateTime.now();
    }
    
    public CheckoutResponse(boolean success, String message) {
        this();
        this.success = success;
        this.message = message;
    }
    
    // Static factory methods
    public static CheckoutResponse success(String orderId, String paymentSessionId, String paymentUrl, BigDecimal totalAmount) {
        CheckoutResponse response = new CheckoutResponse(true, "Checkout initiated successfully");
        response.setOrderId(orderId);
        response.setPaymentSessionId(paymentSessionId);
        response.setPaymentUrl(paymentUrl);
        response.setTotalAmount(totalAmount);
        response.setOrderStatus("PENDING");
        return response;
    }
    
    public static CheckoutResponse failure(String message, String errorCode) {
        CheckoutResponse response = new CheckoutResponse(false, message);
        response.setErrorCode(errorCode);
        return response;
    }
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getPaymentSessionId() { return paymentSessionId; }
    public void setPaymentSessionId(String paymentSessionId) { this.paymentSessionId = paymentSessionId; }
    
    public String getPaymentUrl() { return paymentUrl; }
    public void setPaymentUrl(String paymentUrl) { this.paymentUrl = paymentUrl; }
    
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }
    
    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    
    // Helper methods
    public void addWarning(String warning) {
        this.warnings.add(warning);
    }
    
    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }
}