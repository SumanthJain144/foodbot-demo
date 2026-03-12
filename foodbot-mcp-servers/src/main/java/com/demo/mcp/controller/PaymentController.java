package com.demo.mcp.controller;

import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

/**
 * Payment MCP Server
 * Simulates Razorpay / Stripe integration exposed as an MCP server.
 */
@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "*")
class PaymentController {

    @PostMapping("/process")
    public String processPayment(@RequestBody Map<String, Object> body) {
        String orderId = (String) body.get("orderId");
        Object amountObj = body.get("amount");
        String method = (String) body.getOrDefault("method", "UPI");

        double amount = amountObj instanceof Number ? ((Number) amountObj).doubleValue() : 0;
        String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        System.out.println("[payment-server] processPayment: " + orderId + " ₹" + amount + " via " + method);

        return String.format("Payment SUCCESS! TxnID: %s | Amount: ₹%.0f | Method: %s | Order: %s",
                txnId, amount, method, orderId);
    }

    @PostMapping("/invoice")
    public String sendInvoice(@RequestParam String orderId, @RequestParam String email) {
        System.out.println("[payment-server] sendInvoice: " + orderId + " → " + email);

        return String.format("Invoice sent to %s | Download: https://spicegarden.in/invoice/%s | Valid 30 days",
                email, orderId);
    }

    @GetMapping("/health")
    public String health() {
        return "payment-server: OK";
    }
}
