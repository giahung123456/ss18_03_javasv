package com.example.ss18_03.service;

import com.example.ss18_03.model.dto.OrderItemRequest;
import com.example.ss18_03.model.dto.OrderRequest;
import com.example.ss18_03.model.entity.Order;
import com.example.ss18_03.model.entity.OrderItem;
import com.example.ss18_03.model.entity.Product;
import com.example.ss18_03.model.entity.User;
import com.example.ss18_03.repository.OrderRepository;
import com.example.ss18_03.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;


    @Transactional
    public Order createOrder(OrderRequest orderRequest, User user) {
        Order order = new Order();
        order.setUser(user);
        order.setCreatedDate(LocalDateTime.now());
        order.setStatus("PENDING");

        BigDecimal totalMoney = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest itemReq : orderRequest.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + itemReq.getProductId()));

            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalMoney = totalMoney.add(itemTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .priceBuy(product.getPrice())
                    .build();

            orderItems.add(orderItem);
        }

        order.setTotalMoney(totalMoney);
        order.setOrderItems(orderItems);

        return orderRepository.save(order);
    }


    public List<Order> getMyOrderHistory(User user) {
        return orderRepository.findByUserOrderByCreatedDateDesc(user);
    }


    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }


    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + orderId));


        order.setStatus(status.toUpperCase());
        return orderRepository.save(order);
    }
}