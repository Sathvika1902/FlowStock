package com.flowstock.order.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Published by Inventory Service after attempting to reserve stock. */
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
