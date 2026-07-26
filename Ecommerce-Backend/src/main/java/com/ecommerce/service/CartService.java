package com.ecommerce.service;

import com.ecommerce.dto.CartRequest;
import com.ecommerce.dto.CartResponse;
import com.ecommerce.dto.UpdateCartRequest;

public interface CartService {

    CartResponse addToCart(CartRequest request);

    CartResponse getCart(Long userId);

    CartResponse updateQuantity(Long cartItemId,
                                UpdateCartRequest request);

    void removeItem(Long cartItemId);

    void clearCart(Long userId);

}