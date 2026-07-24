package com.flowstock.order.service;

import com.flowstock.order.Topics;
import com.flowstock.order.dto.OrderRequest;
import com.flowstock.order.event.InventoryUpdatedEvent;
import com.flowstock.order.event.OrderPlacedEvent;
import com.flowstock.order.model.Order;
import com.flowstock.order.model.OrderStatus;
import com.flowstock.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    /** Persists a new order as PENDING and publishes an OrderPlaced event. */
    public Order placeOrder(OrderRequest request) {
        Order order = Order.builder()
                .id(UUID.randomUUID().toString())
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .status(OrderStatus.PENDING)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        orderRepository.save(order);

        OrderPlacedEvent event = new OrderPlacedEvent(
                order.getId(), order.getProductId(), order.getQuantity(), order.getCreatedAt());
        // Key by orderId so all events for an order land on the same partition (ordering).
        kafkaTemplate.send(Topics.ORDER_EVENTS, order.getId(), event);

        log.info("Placed order {} -> published OrderPlaced (product={}, qty={})",
                order.getId(), order.getProductId(), order.getQuantity());
        return order;
    }

    /** Finalizes an order once the inventory result comes back. */
    public void applyInventoryResult(InventoryUpdatedEvent event) {
        orderRepository.findById(event.getOrderId()).ifPresentOrElse(order -> {
            if ("RESERVED".equals(event.getStatus())) {
                order.setStatus(OrderStatus.CONFIRMED);
                order.setStatusReason("Stock reserved. Remaining: " + event.getRemainingStock());
            } else {
                order.setStatus(OrderStatus.REJECTED);
                order.setStatusReason(event.getMessage());
            }
            order.setUpdatedAt(Instant.now());
            orderRepository.save(order);
            log.info("Order {} -> {} ({})", order.getId(), order.getStatus(), order.getStatusReason());
        }, () -> log.warn("Received inventory result for unknown order {}", event.getOrderId()));
    }

    public Order getOrder(String id) {
        return orderRepository.findById(id).orElse(null);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}
