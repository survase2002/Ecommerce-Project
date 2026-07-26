package com.ecommerce.service;

import java.util.List;

import com.ecommerce.dto.OrderRequest;
import com.ecommerce.dto.OrderResponse;
import com.ecommerce.entity.OrderStatus;

public interface OrderService {

    OrderResponse placeOrder(OrderRequest request);

    List<OrderResponse> getOrders(Long userId);

    OrderResponse getOrderById(Long orderId);

    OrderResponse updateOrderStatus(Long orderId,
                                    OrderStatus status);

    void cancelOrder(Long orderId);

}