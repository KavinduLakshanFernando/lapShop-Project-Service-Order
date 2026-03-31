package com.ijse.eca.orders.service;

import com.ijse.eca.orders.api.dto.CreateOrderRequest;
import com.ijse.eca.orders.api.dto.UpdateOrderStatusRequest;
import com.ijse.eca.orders.domain.Order;
import com.ijse.eca.orders.repo.OrderRepository;
import com.ijse.eca.orders.web.NotFoundException;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order place(CreateOrderRequest request) {
        return orderRepository.save(new Order(request.userId(), request.productId(), request.quantity(), Instant.now()));
    }

    public List<Order> listByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public List<Order> listAll() {
        return orderRepository.findAll();
    }

    public Order getById(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
    }

    public Order updateStatus(String id, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        order.setStatus(request.status());
        Order updated = orderRepository.save(order);
        log.info("Updated order status. orderId={}, status={}", id, request.status());
        return updated;
    }

    public Order complete(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        order.setStatus("COMPLETED");
        Order updated = orderRepository.save(order);
        log.info("Completed order. orderId={}", id);
        return updated;
    }

    public void delete(String id) {
        orderRepository.deleteById(id);
        log.info("Deleted order. orderId={}", id);
    }
}

