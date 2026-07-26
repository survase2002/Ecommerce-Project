package com.ecommerce.dto;

import java.util.List;

public class CartResponse {

    private Long cartId;

    private Long userId;

    private List<CartItemResponse> items;

    private double totalPrice;

    public CartResponse() {
    }

    public CartResponse(Long cartId,
                        Long userId,
                        List<CartItemResponse> items,
                        double totalPrice) {

        this.cartId = cartId;
        this.userId = userId;
        this.items = items;
        this.totalPrice = totalPrice;
    }

    public Long getCartId() {
        return cartId;
    }

    public Long getUserId() {
        return userId;
    }

    public List<CartItemResponse> getItems() {
        return items;
    }

    public double getTotalPrice() {
        return totalPrice;
    }
}