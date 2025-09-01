package com.ecommerce.shop_service.dto;

public class CartItemResponse {
    private Long id;
    private Long userId;
    private Long productId;
    private int quantity;
    private double totalPrice;

    public CartItemResponse(Long id, Long userId, Long productId, int quantity, double totalPrice) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
}
