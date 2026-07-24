package com.flowstock.inventory.kafka;

import com.flowstock.inventory.Topics;
import com.flowstock.inventory.event.OrderPlacedEvent;
import com.flowstock.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventListener {

    private final InventoryService inventoryService;

    @KafkaListener(topics = Topics.ORDER_EVENTS, groupId = "inventory-service")
    public void onOrderPlaced(OrderPlacedEvent event) {
        log.info("Consumed OrderPlaced for order {} (product={}, qty={})",
                event.getOrderId(), event.getProductId(), event.getQuantity());
        inventoryService.handleOrderPlaced(event);
    }
}
