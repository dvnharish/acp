package com.acp.ecommerce.dto;

import com.acp.ecommerce.model.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public class ShippingRequest {
    
    @Valid
    @NotNull(message = "Cart is required")
    private Cart cart;
    
    @Valid
    @NotNull(message = "Shipping address is required")
    private Address shippingAddress;
    
    // Constructors
    public ShippingRequest() {}
    
    public ShippingRequest(Cart cart, Address shippingAddress) {
        this.cart = cart;
        this.shippingAddress = shippingAddress;
    }
    
    // Getters and Setters
    public Cart getCart() { return cart; }
    public void setCart(Cart cart) { this.cart = cart; }
    
    public Address getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(Address shippingAddress) { this.shippingAddress = shippingAddress; }
}