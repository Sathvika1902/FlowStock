package com.flowstock.inventory.config;

import com.flowstock.inventory.model.InventoryItem;
import com.flowstock.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Loads a demo product catalog the first time the service starts (only if the
 * inventory table is empty), so the storefront has something to show.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final InventoryRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            log.info("Catalog already seeded ({} products) — skipping.", repository.count());
            return;
        }
        List<InventoryItem> catalog = List.of(
            item("LAPTOP-1",    "Aurora 14 Laptop",       "💻", 65999, 8,  "Electronics", "14\" display, 16GB RAM, 512GB SSD. Built for work and play."),
            item("PHONE-1",     "Nova 5G Smartphone",     "📱", 28499, 15, "Electronics", "6.5\" AMOLED, 128GB, triple camera, all-day battery."),
            item("HEADPHONE-1", "BassPro Headphones",     "🎧", 2999,  25, "Audio",       "Wireless over-ear with active noise cancellation."),
            item("WATCH-1",     "PulseFit Smart Watch",   "⌚", 4499,  12, "Wearables",   "Heart-rate, GPS, 7-day battery, water resistant."),
            item("SHOE-1",      "StrideMax Sneakers",     "👟", 3299,  20, "Fashion",     "Lightweight cushioned running shoes. Unisex."),
            item("CAMERA-1",    "SnapCam 4K",             "📷", 18999, 5,  "Electronics", "4K mirrorless camera with 18-55mm kit lens."),
            item("COFFEE-1",    "MorningBrew Maker",      "☕", 5499,  10, "Home",        "Programmable drip coffee maker, 12-cup carafe."),
            item("BACKPACK-1",  "TrailPack 30L Backpack", "🎒", 1999,  30, "Fashion",     "Water-resistant daypack with laptop sleeve.")
        );
        repository.saveAll(catalog);
        log.info("Seeded {} demo products into the catalog.", catalog.size());
    }

    private InventoryItem item(String id, String name, String emoji, double price,
                              int stock, String category, String description) {
        return InventoryItem.builder()
                .productId(id).name(name).emoji(emoji).price(price)
                .stock(stock).category(category).description(description)
                .build();
    }
}
