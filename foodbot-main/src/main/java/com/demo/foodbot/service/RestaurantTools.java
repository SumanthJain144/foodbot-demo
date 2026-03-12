package com.demo.foodbot.service;

import com.demo.foodbot.config.StepCollector;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * All @Tool methods for the restaurant.
 * These are the Java methods the LLM can autonomously invoke.
 *
 * Spring bean — injected into ChatService, wired into AiServices.
 */
@Component
public class RestaurantTools {

    private final Map<String, String> activeOrders = new LinkedHashMap<>();
    private final Map<String, List<String>> orderHistory = new HashMap<>();

    private static final Map<String, Integer> INVENTORY = Map.of(
            "Chicken Biryani", 5,
            "Veg Biryani", 12,
            "Masala Dosa", 20,
            "Paneer Tikka", 2,
            "Mutton Biryani", 0,
            "Masala Chai", 50,
            "Gulab Jamun", 8,
            "Paneer Butter Masala", 7
    );

    private static final Map<String, Double> PRICES = Map.of(
            "Chicken Biryani", 250.0,
            "Veg Biryani", 200.0,
            "Masala Dosa", 80.0,
            "Paneer Tikka", 180.0,
            "Mutton Biryani", 320.0,
            "Masala Chai", 40.0,
            "Gulab Jamun", 60.0,
            "Paneer Butter Masala", 200.0
    );

    @Tool("Get the full restaurant menu with items and prices in Indian Rupees (₹).")
    public String getMenu() {
        StepCollector.toolCall("getMenu", "");
        String result = """
                🍽️ Spice Garden Menu:
                Starters: Paneer Tikka ₹180
                Main Course: Chicken Biryani ₹250, Veg Biryani ₹200, \
                Mutton Biryani ₹320, Masala Dosa ₹80, Paneer Butter Masala ₹200
                Beverages: Masala Chai ₹40
                Desserts: Gulab Jamun ₹60
                """;
        StepCollector.toolResult("getMenu", "Full menu returned");
        return result;
    }

    @Tool("Check real-time stock availability for a specific menu item. Always check before confirming an order.")
    public String checkStock(String itemName) {
        StepCollector.toolCall("checkStock", itemName);
        int qty = INVENTORY.getOrDefault(itemName, 10);
        String result;
        if (qty == 0) result = itemName + " is OUT OF STOCK  — suggest an alternative";
        else if (qty <= 3) result = itemName + " is LOW STOCK  (only " + qty + " left)";
        else result = itemName + " is AVAILABLE (" + qty + " portions ready)";
        StepCollector.toolResult("checkStock", result);
        return result;
    }

    @Tool("Place a food order. Requires: customerName, comma-separated items, paymentMethod (UPI/card/cash). Returns order ID.")
    public String placeOrder(String customerName, String items, String paymentMethod) {
        StepCollector.toolCall("placeOrder", customerName + " | " + items + " | " + paymentMethod);

        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        activeOrders.put(orderId, customerName + ": " + items);
        orderHistory.computeIfAbsent(customerName, k -> new ArrayList<>())
                .add(items + " (just now)");

        double total = Arrays.stream(items.split(","))
                .mapToDouble(item -> PRICES.getOrDefault(item.trim(), 150.0))
                .sum();

        String result = "Order confirmed! ID: " + orderId
                + " | Items: " + items
                + " | Total: ₹" + (int)total
                + " | Payment: " + paymentMethod
                + " | ETA: ~35 mins";
        StepCollector.toolResult("placeOrder", result);
        return result;
    }

    @Tool("Track an existing order by its order ID. Returns current delivery status.")
    public String trackOrder(String orderId) {
        StepCollector.toolCall("trackOrder", orderId);
        String[] statuses = {
            "Order accepted by kitchen ",
            "Being prepared by chef ",
            "Quality check done, packing ",
            "Out for delivery ",
            "Rider 2 mins away! "
        };
        String result = activeOrders.containsKey(orderId)
                ? "Order " + orderId + ": " + statuses[(int)(Math.random() * statuses.length)]
                : "Order " + orderId + " not found. Please verify the ID.";
        StepCollector.toolResult("trackOrder", result);
        return result;
    }

    @Tool("Cancel an existing order by order ID. Returns cancellation confirmation and refund info.")
    public String cancelOrder(String orderId) {
        StepCollector.toolCall("cancelOrder", orderId);
        String result = activeOrders.containsKey(orderId)
                ? "Order " + orderId + " cancelled. Refund of will be processed in 3-5 days 💸"
                : "Order " + orderId + " not found.";
        activeOrders.remove(orderId);
        StepCollector.toolResult("cancelOrder", result);
        return result;
    }

    @Tool("Get order history for a returning customer by name.")
    public String getOrderHistory(String customerName) {
        StepCollector.toolCall("getOrderHistory", customerName);
        var history = orderHistory.getOrDefault(customerName,
                List.of("Chicken Biryani + Masala Chai (3 days ago)",
                        "Paneer Tikka + Naan (last week)"));
        String result = "Past orders for " + customerName + ": " + String.join(" | ", history);
        StepCollector.toolResult("getOrderHistory", result);
        return result;
    }

    @Tool("Get dietary profile and food preferences for a known customer.")
    public String getDietaryProfile(String customerName) {
        StepCollector.toolCall("getDietaryProfile", customerName);
        String result = switch (customerName.toLowerCase()) {
            case "rahul" -> "Vegetarian, nut allergy, prefers mild spice";
            case "priya" -> "Non-vegetarian, loves spicy food";
            case "deepa" -> "Vegan, gluten-free diet";
            default -> "No dietary profile on file for " + customerName + ". Ask the customer directly.";
        };
        StepCollector.toolResult("getDietaryProfile", result);
        return result;
    }

    @Tool("Apply loyalty discount for repeat customers. Returns discount percentage based on visit count.")
    public String applyLoyaltyDiscount(String customerName) {
        StepCollector.toolCall("applyLoyaltyDiscount", customerName);
        int visits = orderHistory.getOrDefault(customerName, List.of()).size();
        String discount = visits >= 5 ? "15%" : visits >= 3 ? "10%" : visits >= 1 ? "5%" : "0%";
        String result = customerName + " has " + visits + " past orders → Loyalty discount: " + discount;
        StepCollector.toolResult("applyLoyaltyDiscount", result);
        return result;
    }

    @Tool("Send SMS confirmation to customer's phone number with order ID and ETA.")
    public String sendSmsConfirmation(String phoneNumber, String orderId, String eta) {
        StepCollector.toolCall("sendSmsConfirmation", phoneNumber + " | " + orderId);
        String result = "SMS sent to " + phoneNumber + ": 'Your order " + orderId + " is confirmed! ETA: " + eta + "'";
        StepCollector.toolResult("sendSmsConfirmation", result);
        return result;
    }

    // Expose last placed order ID for convenience
    public Optional<String> getLastOrderId() {
        return activeOrders.isEmpty() ? Optional.empty()
                : activeOrders.keySet().stream().reduce((a, b) -> b);
    }
}
