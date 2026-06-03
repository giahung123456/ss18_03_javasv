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

    // 1. Tạo đơn hàng mới
    @Transactional
    public Order createOrder(OrderRequest orderRequest, User user) {
        Order order = new Order();
        order.setUser(user);
        order.setCreatedDate(LocalDateTime.now());
        order.setStatus("PENDING"); // Mặc định là Chờ xử lý

        BigDecimal totalMoney = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest itemReq : orderRequest.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + itemReq.getProductId()));

            // Tính tổng tiền cho từng sản phẩm và cộng dồn vào hóa đơn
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

    // 2. Xem lịch sử đơn hàng của bản thân khách hàng
    public List<Order> getMyOrderHistory(User user) {
        return orderRepository.findByUserOrderByCreatedDateDesc(user);
    }

    // 3. Xem tất cả đơn hàng hệ thống (Staff / Admin)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // 4. Cập nhật trạng thái đơn hàng (Staff)
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng với ID: " + orderId));

        // Bạn có thể chuẩn hóa chữ hoa/thường: CONFIRMED, DELIVERED, CANCELLED...
        order.setStatus(status.toUpperCase());
        return orderRepository.save(order);
    }
}