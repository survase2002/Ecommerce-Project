package com.ecommerce.dto;

import jakarta.validation.constraints.NotNull;

public class OrderRequest {

    @NotNull(message = "User Id is Required")
    private Long userId;

    private String shippingAddress;

    public OrderRequest() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
    
    
    
    
    
}