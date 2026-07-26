package com.ecommerce.dto;

public class OrderItemResponse {

    private Long productId;

    private String productName;

    private double price;

    private int quantity;

    private double subTotal;

    public OrderItemResponse() {
    }

    public OrderItemResponse(Long productId,
                             String productName,
                             double price,
                             int quantity,
                             double subTotal) {

        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.subTotal = subTotal;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getSubTotal() {
        return subTotal;
    }
}