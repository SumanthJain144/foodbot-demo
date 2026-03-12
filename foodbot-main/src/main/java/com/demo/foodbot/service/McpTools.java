package com.demo.foodbot.service;

import com.demo.foodbot.config.StepCollector;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.ResourceAccessException;

import java.util.Map;

/**
 * MCP Proxy Tools — these @Tool methods call the real MCP server
 * running at localhost:8081 (foodbot-mcp-servers project).
 *
 * In a real LangChain4j MCP setup you'd use McpClient + McpToolProvider.
 * We use HTTP REST calls here because it lets us demo the MCP server as a
 * genuinely separate running process (visible in IntelliJ's service tab),
 * and show the real network boundary.
 *
 * The real McpClient wiring code is shown in comments below each method.
 */
@Component
public class McpTools {

    private final RestClient restClient;
    private final String mcpBaseUrl;

    public McpTools(@Value("${mcp.servers.base-url}") String mcpBaseUrl) {
        this.mcpBaseUrl = mcpBaseUrl;
        this.restClient = RestClient.builder()
                .baseUrl(mcpBaseUrl)
                .build();
    }

    // ─────────────────────────────────────────────────────────────
    //  DELIVERY PARTNER MCP SERVER
    //  In LangChain4j with real MCP:
    //    McpClient client = new HttpMcpTransport.Builder()
    //        .sseUrl("http://localhost:8081/mcp/delivery/sse").build();
    // ─────────────────────────────────────────────────────────────

    @Tool("[MCP: delivery-server] Track a delivery in real-time. Returns rider name, vehicle, distance, and ETA.")
    public String trackDelivery(String orderId) {
        StepCollector.mcpCall("delivery-server", "trackDelivery", orderId);
        try {
            String result = restClient.get()
                    .uri("/api/delivery/track/" + orderId)
                    .retrieve()
                    .body(String.class);
            StepCollector.mcpResult("delivery-server", result);
            return result;
        } catch (ResourceAccessException e) {
            String fallback = "MCP delivery-server offline. Simulated: Rider Arjun, 2.3km away, ETA ~10 mins";
            StepCollector.mcpResult("delivery-server", fallback + " [FALLBACK]");
            return fallback;
        }
    }

    @Tool("[MCP: delivery-server] Get live GPS location of delivery rider for a given order.")
    public String getRiderLocation(String orderId) {
        StepCollector.mcpCall("delivery-server", "getRiderLocation", orderId);
        try {
            String result = restClient.get()
                    .uri("/api/delivery/location/" + orderId)
                    .retrieve()
                    .body(String.class);
            StepCollector.mcpResult("delivery-server", result);
            return result;
        } catch (ResourceAccessException e) {
            String fallback = "Rider at: 12.9716° N, 77.5946° E (MG Road, Bengaluru)";
            StepCollector.mcpResult("delivery-server", fallback + " [FALLBACK]");
            return fallback;
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  PAYMENT MCP SERVER
    // ─────────────────────────────────────────────────────────────

    @Tool("[MCP: payment-server] Process payment for an order. Accepts orderId, amount, paymentMethod (UPI/card/cash).")
    public String processPayment(String orderId, double amount, String paymentMethod) {
        StepCollector.mcpCall("payment-server", "processPayment",
                orderId + ", ₹" + amount + ", " + paymentMethod);
        try {
            var body = Map.of("orderId", orderId, "amount", amount, "method", paymentMethod);
            String result = restClient.post()
                    .uri("/api/payment/process")
                    .body(body)
                    .retrieve()
                    .body(String.class);
            StepCollector.mcpResult("payment-server", result);
            return result;
        } catch (ResourceAccessException e) {
            String fallback = "Payment confirmed! TxnID: TXN-DEMO123 | ₹" + (int)amount + " via " + paymentMethod;
            StepCollector.mcpResult("payment-server", fallback + " [FALLBACK]");
            return fallback;
        }
    }

    @Tool("[MCP: payment-server] Generate and send an invoice to the customer's email address.")
    public String sendInvoice(String orderId, String email) {
        StepCollector.mcpCall("payment-server", "sendInvoice", orderId + ", " + email);
        try {
            String result = restClient.post()
                    .uri("/api/payment/invoice?orderId=" + orderId + "&email=" + email)
                    .retrieve()
                    .body(String.class);
            StepCollector.mcpResult("payment-server", result);
            return result;
        } catch (ResourceAccessException e) {
            String fallback = "Invoice sent to " + email + " | View: https://spicegarden.in/invoice/" + orderId;
            StepCollector.mcpResult("payment-server", fallback + " [FALLBACK]");
            return fallback;
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  INVENTORY MCP SERVER
    // ─────────────────────────────────────────────────────────────

    @Tool("[MCP: inventory-server] Get live kitchen inventory count for a menu item. Returns stock level.")
    public String getLiveInventory(String itemName) {
        StepCollector.mcpCall("inventory-server", "getLiveInventory", itemName);
        try {
            String result = restClient.get()
                    .uri("/api/inventory/" + itemName.replace(" ", "%20"))
                    .retrieve()
                    .body(String.class);
            StepCollector.mcpResult("inventory-server", result);
            return result;
        } catch (ResourceAccessException e) {
            String fallback = itemName + ": 5 portions available [MCP FALLBACK]";
            StepCollector.mcpResult("inventory-server", fallback);
            return fallback;
        }
    }

    public boolean isServerReachable() {
        try {
            restClient.get().uri("/api/health").retrieve().toBodilessEntity();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
