package com.ecommerce.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.ecommerce.entity.OrderStatus;

public class OrderResponse {

    private Long orderId;

    private String customerName;

    private List<OrderItemResponse> items;

    private double totalAmount;

    private OrderStatus status;

    private String shippingAddress;

    private LocalDateTime orderDate;

    public OrderResponse() {
    }

    public OrderResponse(Long orderId,
                         String customerName,
                         List<OrderItemResponse> items,
                         double totalAmount,
                         OrderStatus status,
                         String shippingAddress,
                         LocalDateTime orderDate) {

        this.orderId = orderId;
        this.customerName = customerName;
        this.items = items;
        this.totalAmount = totalAmount;
        this.status = status;
        this.shippingAddress = shippingAddress;
        this.orderDate = orderDate;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<OrderItemResponse> getItems() {
        return items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }
}