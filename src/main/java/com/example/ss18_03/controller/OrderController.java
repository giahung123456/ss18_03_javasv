package com.example.ss18_03.controller;

import com.example.ss18_03.model.dto.OrderRequest;
import com.example.ss18_03.model.entity.Order;
import com.example.ss18_03.model.entity.User;
import com.example.ss18_03.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequest orderRequest,
                                             @AuthenticationPrincipal User user) {
        return new ResponseEntity<>(orderService.createOrder(orderRequest, user), HttpStatus.CREATED);
    }

    @GetMapping("/my")
    public ResponseEntity<List<Order>> getMyOrders(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(orderService.getMyOrderHistory(user));
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }


    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id,
                                              @RequestBody Map<String, String> statusRequest) {
        String status = statusRequest.get("status");
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status));
    }
}