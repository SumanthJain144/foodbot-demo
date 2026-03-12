package com.demo.mcp.controller;

import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Random;

/**
 * Delivery Partner MCP Server
 *
 * In a real LangChain4j MCP setup this would expose tools via SSE:
 *   GET /mcp/delivery/sse  — tool discovery stream
 *   POST /mcp/delivery/call — tool invocation
 *
 * For this demo we expose plain REST endpoints.
 * The main app's McpTools.java calls these via RestClient.
 * The concept is identical — it's a separate process, separate codebase,
 * owned by a separate team (the delivery partner).
 */
@RestController
@RequestMapping("/api/delivery")
@CrossOrigin(origins = "*")
public class DeliveryController {

    private static final Map<String, Map<String, String>> DELIVERIES = Map.of(
        "ORD-001", Map.of(
            "rider", "Arjun Kumar",
            "vehicle", " Royal Enfield",
            "distance", "2.3 km",
            "eta", "~10 mins",
            "lat", "12.9716",
            "lng", "77.5946",
            "status", "Out for delivery"
        ),
        "ORD-002", Map.of(
            "rider", "Priya Sharma",
            "vehicle", "🚲 Electric Cycle",
            "distance", "0.5 km",
            "eta", "~2 mins",
            "lat", "12.9720",
            "lng", "77.5952",
            "status", "Almost there!"
        )
    );

    private static final String[] LIVE_STATUSES = {
        "Picked up from restaurant ",
        "On the way — 3 km remaining ",
        "Navigating traffic — slight delay ",
        "2 mins away! Get ready! ",
        "Arrived at your location "
    };

    @GetMapping("/track/{orderId}")
    public String trackDelivery(@PathVariable String orderId) {
        System.out.println("[delivery-server] trackDelivery: " + orderId);

        var info = DELIVERIES.get(orderId.toUpperCase());
        if (info != null) {
            return String.format("Rider: %s | Vehicle: %s | Distance: %s | ETA: %s | Status: %s",
                    info.get("rider"), info.get("vehicle"),
                    info.get("distance"), info.get("eta"), info.get("status"));
        }

        // For any other order ID, return a random live status
        String status = LIVE_STATUSES[new Random().nextInt(LIVE_STATUSES.length)];
        return String.format("Rider: Ravi M | Vehicle: | Status: %s | ETA: ~15 mins", status);
    }

    @GetMapping("/location/{orderId}")
    public String getRiderLocation(@PathVariable String orderId) {
        System.out.println("[delivery-server] getRiderLocation: " + orderId);

        var info = DELIVERIES.get(orderId.toUpperCase());
        if (info != null) {
            return String.format("Rider at: %s° N, %s° E (Bengaluru, near MG Road)",
                    info.get("lat"), info.get("lng"));
        }
        return "Rider at: 12.9350° N, 77.6145° E (Bengaluru, near Koramangala)";
    }

    @GetMapping("/health")
    public String health() {
        return "delivery-server: OK";
    }
}
