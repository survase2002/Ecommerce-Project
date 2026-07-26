package com.ecommerce.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ecommerce.dto.CartItemResponse;
import com.ecommerce.dto.CartRequest;
import com.ecommerce.dto.CartResponse;
import com.ecommerce.dto.UpdateCartRequest;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CartItemRepository;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartServiceImpl(CartRepository cartRepository,
                           CartItemRepository cartItemRepository,
                           ProductRepository productRepository,
                           UserRepository userRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // ==============================
    // Add To Cart
    // ==============================

    @Override
    public CartResponse addToCart(CartRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User Not Found"));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product Not Found"));

        if (!product.isInStock(request.getQuantity())) {
            throw new RuntimeException("Insufficient Stock");
        }

        Cart cart = getOrCreateCart(user);

        CartItem cartItem = cartItemRepository
                .findByCartAndProduct(cart, product)
                .orElse(null);

        if (cartItem != null) {

            cartItem.setQuantity(
                    cartItem.getQuantity() + request.getQuantity());

            cartItem.calculateSubTotal();

            cartItemRepository.save(cartItem);

        } else {

            CartItem item = new CartItem();

            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(request.getQuantity());

            item.calculateSubTotal();

            cartItemRepository.save(item);

            cart.getCartItems().add(item);
        }

        calculateCartTotal(cart);

        cartRepository.save(cart);

        return mapToCartResponse(cart);
    }

    // ==============================
    // Get Or Create Cart
    // ==============================

    private Cart getOrCreateCart(User user) {

        return cartRepository.findByUser(user)
                .orElseGet(() -> {

                    Cart cart = new Cart();

                    cart.setUser(user);

                    cart.setTotalPrice(0);

                    return cartRepository.save(cart);

                });

    }

    // ==============================
    // Calculate Total Price
    // ==============================

    private void calculateCartTotal(Cart cart) {

        double total = 0;

        for (CartItem item : cart.getCartItems()) {

            item.calculateSubTotal();

            total += item.getSubTotal();

        }

        cart.setTotalPrice(total);

    }

    // ==============================
    // Convert Entity -> DTO
    // ==============================

    private CartResponse mapToCartResponse(Cart cart) {

        List<CartItemResponse> items = new ArrayList<>();

        for (CartItem item : cart.getCartItems()) {

            CartItemResponse response = new CartItemResponse(

                    item.getProduct().getId(),

                    item.getProduct().getProductName(),

                    item.getProduct().getPrice(),

                    item.getQuantity(),

                    item.getSubTotal()

            );

            items.add(response);

        }

        return new CartResponse(

                cart.getId(),

                cart.getUser().getId(),

                items,

                cart.getTotalPrice()

        );

    }

    @Override
    public CartResponse updateQuantity(Long cartItemId,
                                       UpdateCartRequest request) {

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart Item Not Found"));

        Product product = cartItem.getProduct();

        if (!product.isInStock(request.getQuantity())) {
            throw new RuntimeException("Insufficient Stock");
        }

        cartItem.setQuantity(request.getQuantity());

        cartItem.calculateSubTotal();

        cartItemRepository.save(cartItem);

        Cart cart = cartItem.getCart();

        calculateCartTotal(cart);

        cartRepository.save(cart);

        return mapToCartResponse(cart);
    }
    
    @Override
    public void removeItem(Long cartItemId) {

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart Item Not Found"));

        Cart cart = cartItem.getCart();

        cart.getCartItems().remove(cartItem);

        cartItemRepository.delete(cartItem);

        calculateCartTotal(cart);

        cartRepository.save(cart);
    }
    
    @Override
    public void clearCart(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User Not Found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart Not Found"));

        cartItemRepository.deleteAll(cart.getCartItems());

        cart.getCartItems().clear();

        cart.setTotalPrice(0);

        cartRepository.save(cart);
    }
    
    @Override
    public CartResponse getCart(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User Not Found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart Not Found"));

        calculateCartTotal(cart);

        return mapToCartResponse(cart);
    }

}