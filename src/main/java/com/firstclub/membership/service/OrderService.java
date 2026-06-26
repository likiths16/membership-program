package com.firstclub.membership.service;

import com.firstclub.membership.dto.request.CreateOrderRequest;
import com.firstclub.membership.entity.Order;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;

    @Transactional
    public Order createOrder(Long userId, CreateOrderRequest request) {
        User user = userService.findById(userId);
        Order order = Order.builder()
                .user(user)
                .totalAmount(request.getTotalAmount())
                .orderDate(request.getOrderDate())
                .status(request.getStatus() != null ? request.getStatus() : "COMPLETED")
                .build();
        return orderRepository.save(order);
    }
}
