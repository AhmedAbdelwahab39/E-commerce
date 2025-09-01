package com.ecommerce.shop_service.service;

import com.ecommerce.shop_service.dto.CartItemResponse;
import com.ecommerce.shop_service.model.CartItem;
import com.ecommerce.shop_service.model.Order;
import com.ecommerce.shop_service.model.Product;
import com.ecommerce.shop_service.repository.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductService productService;
    private final RestTemplate restTemplate;

    public OrderService(OrderRepository orderRepository,
                        CartService cartService,
                        ProductService productService,
                        RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.cartService = cartService;
        this.productService = productService;
        this.restTemplate = restTemplate;
    }

    public Order createOrder(Long userId, String paymentMethodString) {
        List<CartItemResponse> cartItems = cartService.getCartItems(userId);
        if (cartItems.isEmpty()) throw new RuntimeException("Cart is empty");

        double totalAmount = 0.0;
        for (CartItemResponse item : cartItems) {
            Product product = productService.getProductById(item.getProductId());
            totalAmount += product.getPrice() * item.getQuantity();
        }


        ResponseEntity<WalletResponse> walletResponse = restTemplate.getForEntity(
                "http://localhost:8080/wallet/" + userId, WalletResponse.class
        );

        if (!walletResponse.getStatusCode().is2xxSuccessful() || walletResponse.getBody() == null) {
            throw new RuntimeException("Wallet not found");
        }

        double walletBalance = walletResponse.getBody().getBalance();

        Order order = new Order();
        order.setUserId(userId);
        order.setPaymentMethod(Order.PaymentMethod.valueOf(paymentMethodString));

        if (walletBalance >= totalAmount) {
            order.setStatus(Order.OrderStatus.PAID);
            order.setTotalAmount(totalAmount);
            orderRepository.save(order);


            restTemplate.postForObject(
                    "http://localhost:8080/wallet/deduct",
                    new DeductRequest(userId, totalAmount),
                    Void.class
            );


            for (CartItemResponse item : cartItems) {
                productService.reduceStock(item.getProductId(), item.getQuantity());
            }

        } else {
            order.setStatus(Order.OrderStatus.FAILED);
            order.setTotalAmount(totalAmount);
            orderRepository.save(order);
        }


        cartService.deleteCartItems(userId);

        return order;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }



    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }


    public static class DeductRequest {
        private Long userId;
        private Double amount;

        public DeductRequest(Long userId, Double amount) {
            this.userId = userId;
            this.amount = amount;
        }

        public Long getUserId() { return userId; }
        public Double getAmount() { return amount; }
    }

    public static class WalletResponse {
        private Double balance;

        public Double getBalance() { return balance; }
        public void setBalance(Double balance) { this.balance = balance; }
    }
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

}
