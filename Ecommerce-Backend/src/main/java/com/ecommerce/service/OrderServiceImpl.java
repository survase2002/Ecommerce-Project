package com.ecommerce.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ecommerce.dto.OrderItemResponse;
import com.ecommerce.dto.OrderRequest;
import com.ecommerce.dto.OrderResponse;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.OrderItemRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
                            OrderItemRepository orderItemRepository,
                            CartRepository cartRepository,
                            ProductRepository productRepository,
                            UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }
    @Override
    public OrderResponse placeOrder(OrderRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User Not Found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart Not Found"));

        if (cart.getCartItems().isEmpty()) {
            throw new RuntimeException("Cart is Empty");
        }

        Order order = new Order();

        order.setUser(user);

        order.setStatus(OrderStatus.PENDING);

        order.setOrderDate(LocalDateTime.now());

        order.setShippingAddress(request.getShippingAddress());

        order.setTotalAmount(0);

        Order savedOrder = orderRepository.save(order);

        double totalAmount = 0;

        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cart.getCartItems()) {

            Product product = cartItem.getProduct();

            if (!product.isInStock(cartItem.getQuantity())) {
                throw new RuntimeException(
                        product.getProductName() + " Out Of Stock");
            }

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(savedOrder);

            orderItem.setProduct(product);

            orderItem.setQuantity(cartItem.getQuantity());

            orderItem.setPrice(product.getPrice());

            orderItem.setSubTotal(
                    product.getPrice() * cartItem.getQuantity());

            totalAmount += orderItem.getSubTotal();

            orderItems.add(orderItem);
        }
     // Save All Order Items

        for (OrderItem item : orderItems) {

            Product product = item.getProduct();

            // Reduce Product Stock
            product.reduceStock(item.getQuantity());

            productRepository.save(product);

            orderItemRepository.save(item);
        }

        // Update Total Amount
        savedOrder.setTotalAmount(totalAmount);

        savedOrder.setOrderItems(orderItems);

        // Save Order
        orderRepository.save(savedOrder);

        // Clear Cart
        cart.getCartItems().clear();

        cart.setTotalPrice(0);

        cartRepository.save(cart);

        // Return Response
        return mapToOrderResponse(savedOrder);

        }
    private OrderResponse mapToOrderResponse(Order order) {

        List<OrderItemResponse> items = new ArrayList<>();

        for (OrderItem item : order.getOrderItems()) {

            OrderItemResponse response = new OrderItemResponse(

                    item.getProduct().getId(),

                    item.getProduct().getProductName(),

                    item.getPrice(),

                    item.getQuantity(),

                    item.getSubTotal()

            );

            items.add(response);

        }

        return new OrderResponse(

                order.getId(),

                order.getUser().getFullName(),

                items,

                order.getTotalAmount(),

                order.getStatus(),

                order.getShippingAddress(),

                order.getOrderDate()

        );

    }
    
    @Override
    public List<OrderResponse> getOrders(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User Not Found"));

        return orderRepository.findByUser(user)
                .stream()
                .map(this::mapToOrderResponse)
                .toList();
    }
    @Override
    public OrderResponse getOrderById(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order Not Found"));

        return mapToOrderResponse(order);
    }
    
    @Override
    public OrderResponse updateOrderStatus(Long orderId,
                                           OrderStatus status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order Not Found"));

        order.setStatus(status);

        orderRepository.save(order);

        return mapToOrderResponse(order);
    }
    
    @Override
    public void cancelOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order Not Found"));

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new RuntimeException(
                    "Delivered Order Cannot Be Cancelled");
        }

        // Restore Product Stock
        for (OrderItem item : order.getOrderItems()) {

            Product product = item.getProduct();

            product.increaseStock(item.getQuantity());

            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CANCELLED);

        orderRepository.save(order);
    }
    
}