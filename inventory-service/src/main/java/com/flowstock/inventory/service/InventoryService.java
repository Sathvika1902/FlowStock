package com.flowstock.inventory.service;

import com.flowstock.inventory.Topics;
import com.flowstock.inventory.config.RedisConfig;
import com.flowstock.inventory.event.InventoryUpdatedEvent;
import com.flowstock.inventory.event.OrderPlacedEvent;
import com.flowstock.inventory.model.InventoryItem;
import com.flowstock.inventory.model.ProcessedEvent;
import com.flowstock.inventory.repository.InventoryRepository;
import com.flowstock.inventory.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final CacheManager cacheManager;

    /**
     * Read stock through the Redis cache. First call for a product hits Postgres and
     * populates Redis; subsequent calls are served from cache until TTL/invalidation.
     */
    @Cacheable(value = RedisConfig.INVENTORY_CACHE, key = "#productId", unless = "#result == null")
    public Integer getStock(String productId) {
        log.info("Cache MISS -> reading stock for {} from Postgres", productId);
        return inventoryRepository.findById(productId)
                .map(InventoryItem::getStock)
                .orElse(null);
    }

    /** Core event handler: reserve stock for an order (idempotent). */
    @Transactional
    public void handleOrderPlaced(OrderPlacedEvent event) {
        // 1. Duplicate-event guard.
        if (processedEventRepository.existsById(event.getOrderId())) {
            log.warn("Duplicate OrderPlaced for order {} ignored", event.getOrderId());
            return;
        }

        InventoryItem item = inventoryRepository.findById(event.getProductId()).orElse(null);

        // 2. Insufficient / missing stock -> reject.
        if (item == null || item.getStock() < event.getQuantity()) {
            int remaining = item == null ? 0 : item.getStock();
            String msg = item == null
                    ? "Unknown product " + event.getProductId()
                    : "Insufficient stock: have " + remaining + ", need " + event.getQuantity();
            publish(new InventoryUpdatedEvent(event.getOrderId(), event.getProductId(),
                    event.getQuantity(), "INSUFFICIENT_STOCK", remaining, msg));
            markProcessed(event.getOrderId());
            log.info("Order {} REJECTED - {}", event.getOrderId(), msg);
            return;
        }

        // 3. Reserve stock, refresh cache write-through, publish success.
        item.setStock(item.getStock() - event.getQuantity());
        inventoryRepository.save(item);
        updateCache(item.getProductId(), item.getStock());

        publish(new InventoryUpdatedEvent(event.getOrderId(), event.getProductId(),
                event.getQuantity(), "RESERVED", item.getStock(), "Stock reserved"));
        markProcessed(event.getOrderId());
        log.info("Order {} RESERVED {} unit(s) of {} -> remaining {}",
                event.getOrderId(), event.getQuantity(), event.getProductId(), item.getStock());
    }

    // ----- inventory admin (REST) -----

    @Transactional
    public InventoryItem upsertItem(String productId, int stock) {
        InventoryItem item = inventoryRepository.findById(productId)
                .orElse(InventoryItem.builder().productId(productId).build());
        item.setStock(stock);
        InventoryItem saved = inventoryRepository.save(item);
        updateCache(productId, stock);   // keep cache consistent with the write
        return saved;
    }

    public List<InventoryItem> getAll() {
        return inventoryRepository.findAll();
    }

    // ----- helpers -----

    private void updateCache(String productId, int stock) {
        var cache = cacheManager.getCache(RedisConfig.INVENTORY_CACHE);
        if (cache != null) {
            cache.put(productId, stock);   // write-through: cache invalidation on update
        }
    }

    private void markProcessed(String orderId) {
        processedEventRepository.save(new ProcessedEvent(orderId, Instant.now()));
    }

    private void publish(InventoryUpdatedEvent event) {
        kafkaTemplate.send(Topics.INVENTORY_EVENTS, event.getOrderId(), event);
    }
}
