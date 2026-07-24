package com.flowstock.order.kafka;

import com.flowstock.order.Topics;
import com.flowstock.order.event.InventoryUpdatedEvent;
import com.flowstock.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryEventListener {

    private final OrderService orderService;

    @KafkaListener(topics = Topics.INVENTORY_EVENTS, groupId = "order-service")
    public void onInventoryUpdated(InventoryUpdatedEvent event) {
        log.info("Consumed InventoryUpdated for order {} status={}", event.getOrderId(), event.getStatus());
        orderService.applyInventoryResult(event);
    }
}
