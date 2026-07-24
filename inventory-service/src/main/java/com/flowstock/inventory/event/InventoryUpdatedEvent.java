package com.flowstock.inventory.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryUpdatedEvent {
    private String orderId;
    private String productId;
    private int quantity;
    private String status;        // RESERVED | INSUFFICIENT_STOCK
    private int remainingStock;
    private String message;
}
