package com.acp.ecommerce.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ShippingCalculation {
    
    private BigDecimal shippingCost;
    private String shippingMethod;
    private int estimatedDays;
    private List<String> notes = new ArrayList<>();
    private boolean success;
    private String errorMessage;
    
    // Constructors
    public ShippingCalculation() {}
    
    public ShippingCalculation(BigDecimal shippingCost, String shippingMethod, int estimatedDays) {
        this.shippingCost = shippingCost;
        this.shippingMethod = shippingMethod;
        this.estimatedDays = estimatedDays;
        this.success = true;
    }
    
    // Static factory methods
    public static ShippingCalculation success(BigDecimal cost, String method, int days) {
        return new ShippingCalculation(cost, method, days);
    }
    
    public static ShippingCalculation error(String errorMessage) {
        ShippingCalculation calc = new ShippingCalculation();
        calc.success = false;
        calc.errorMessage = errorMessage;
        return calc;
    }
    
    // Getters and Setters
    public BigDecimal getShippingCost() { return shippingCost; }
    public void setShippingCost(BigDecimal shippingCost) { this.shippingCost = shippingCost; }
    
    public String getShippingMethod() { return shippingMethod; }
    public void setShippingMethod(String shippingMethod) { this.shippingMethod = shippingMethod; }
    
    public int getEstimatedDays() { return estimatedDays; }
    public void setEstimatedDays(int estimatedDays) { this.estimatedDays = estimatedDays; }
    
    public List<String> getNotes() { return notes; }
    public void setNotes(List<String> notes) { this.notes = notes; }
    
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    
    // Helper methods
    public void addNote(String note) {
        this.notes.add(note);
    }
}