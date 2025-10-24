package com.acp.ecommerce.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Cart {
    
    @Valid
    @NotEmpty(message = "Cart cannot be empty")
    private List<CartItem> items = new ArrayList<>();
    
    private BigDecimal subtotal;
    private BigDecimal shippingCost;
    private BigDecimal totalAmount;
    
    @Email(message = "Valid email is required")
    @NotBlank(message = "Customer email is required")
    private String customerEmail;
    
    // Constructors
    public Cart() {}
    
    public Cart(List<CartItem> items, String customerEmail) {
        this.items = items;
        this.customerEmail = customerEmail;
        calculateTotals();
    }
    
    // Getters and Setters
    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { 
        this.items = items;
        calculateTotals();
    }
    
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    
    public BigDecimal getShippingCost() { return shippingCost; }
    public void setShippingCost(BigDecimal shippingCost) { 
        this.shippingCost = shippingCost;
        calculateTotalAmount();
    }
    
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    
    // Helper methods
    public void addItem(CartItem item) {
        items.add(item);
        calculateTotals();
    }
    
    public void removeItem(CartItem item) {
        items.remove(item);
        calculateTotals();
    }
    
    public int getTotalItemCount() {
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }
    
    private void calculateTotals() {
        this.subtotal = items.stream()
            .map(CartItem::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        calculateTotalAmount();
    }
    
    private void calculateTotalAmount() {
        BigDecimal shipping = shippingCost != null ? shippingCost : BigDecimal.ZERO;
        this.totalAmount = subtotal.add(shipping);
    }
}