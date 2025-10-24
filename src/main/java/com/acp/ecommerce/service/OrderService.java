package com.acp.ecommerce.service;

import com.acp.ecommerce.model.Order;
import com.acp.ecommerce.model.OrderStatus;
import com.acp.ecommerce.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class OrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    
    @Autowired
    private OrderRepository orderRepository;
    
    public Order createOrder(Order order) {
        logger.info("Creating order: {}", order.getOrderId());
        return orderRepository.save(order);
    }
    
    public Optional<Order> getOrder(String orderId) {
        return orderRepository.findById(orderId);
    }
    
    public Order updateOrderStatus(String orderId, OrderStatus status) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(status);
            logger.info("Updated order {} status to {}", orderId, status);
            return orderRepository.save(order);
        }
        return null;
    }
    
    public Order findByPaymentSessionId(String sessionId) {
        return orderRepository.findByPaymentSessionId(sessionId);
    }
}