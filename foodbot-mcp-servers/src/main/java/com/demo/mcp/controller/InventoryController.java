package com.demo.mcp.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Inventory MCP Server
 * Simulates a real-time kitchen inventory system.
 */
@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "*")
class InventoryController {

    private static final Map<String, Integer> STOCK = new java.util.concurrent.ConcurrentHashMap<>(Map.of(
            "Chicken Biryani", 5,
            "Veg Biryani", 12,
            "Masala Dosa", 20,
            "Paneer Tikka", 2,
            "Mutton Biryani", 0,
            "Masala Chai", 50,
            "Gulab Jamun", 8,
            "Paneer Butter Masala", 4
    ));

    @GetMapping("/{itemName}")
    public String getInventory(@PathVariable String itemName) {
        System.out.println("[inventory-server] getLiveInventory: " + itemName);

        int qty = STOCK.getOrDefault(itemName, 10);
        String status;
        if (qty == 0) status = itemName + ": OUT OF STOCK  (kitchen confirmed)";
        else if (qty <= 3) status = itemName + ": LOW STOCK  — only " + qty + " portions left";
        else status = itemName + ": AVAILABLE  — " + qty + " portions ready";

        return status;
    }

    @PostMapping("/reduce/{itemName}")
    public String reduceStock(@PathVariable String itemName, @RequestParam int qty) {
        STOCK.merge(itemName, -qty, Integer::sum);
        return "Stock updated: " + itemName + " now has " + STOCK.getOrDefault(itemName, 0);
    }

    @GetMapping("/health")
    public String health() {
        return "inventory-server: OK";
    }
}

/**
 * Root health check — used by main app to detect if MCP servers are running
 */
@RestController
@CrossOrigin(origins = "*")
class HealthController {
    @GetMapping("/api/health")
    public String health() {
        return "MCP Servers: delivery-server  | payment-server  | inventory-server ";
    }
}
