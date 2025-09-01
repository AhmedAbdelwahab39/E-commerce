package com.ecommerce.shop_service.service;

import com.ecommerce.shop_service.dto.CartItemResponse;
import com.ecommerce.shop_service.model.CartItem;
import com.ecommerce.shop_service.model.Product;
import com.ecommerce.shop_service.repository.CartRepository;
import com.ecommerce.shop_service.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    public CartItem addToCart(CartItem cartItem) {
        return cartRepository.save(cartItem);
    }

    public List<CartItemResponse> getCartItems(Long userId) {
        List<CartItem> cartItems = cartRepository.findByUserId(userId);

        return cartItems.stream().map(item -> {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            double totalPrice = product.getPrice() * item.getQuantity();
            return new CartItemResponse(
                    item.getId(),
                    item.getUserId(),
                    item.getProductId(),
                    item.getQuantity(),
                    totalPrice
            );
        }).toList();
    }

    @Transactional
    public void deleteCartItems(Long userId) {
        cartRepository.deleteByUserId(userId);
    }
}
