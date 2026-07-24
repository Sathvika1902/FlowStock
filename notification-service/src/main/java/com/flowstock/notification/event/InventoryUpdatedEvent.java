package com.flowstock.notification.event;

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
    private String status;
    private int remainingStock;
    private String message;
}
