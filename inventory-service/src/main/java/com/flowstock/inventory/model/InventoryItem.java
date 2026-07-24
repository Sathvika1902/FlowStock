package com.flowstock.inventory.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "inventory")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItem {

    @Id
    private String productId;

    @Column(nullable = false)
    private int stock;

    // ----- catalog details (shown in the storefront) -----
    private String name;
    private double price;
    private String emoji;        // used as the product image
    @Column(length = 1000)
    private String description;
    private String category;

    /** Optimistic lock guards against concurrent stock updates. */
    @Version
    private Long version;
}
