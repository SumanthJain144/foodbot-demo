package com.demo.foodbot.service;

import com.demo.foodbot.config.AgentState;
import com.demo.foodbot.config.StepCollector;
import com.demo.foodbot.model.ChatResponse;
import com.demo.foodbot.model.StepEvent;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final ChatLanguageModel chatModel;
    private final AgentState state;
    private final RestaurantTools restaurantTools;
    private final McpTools mcpTools;

    // ── AiService interfaces ──────────────────────────────────────

    interface BasicBot {
        @SystemMessage("""
                You are FoodBot, a warm and helpful assistant for "Spice Garden" — an Indian restaurant.
                Menu: Chicken Biryani ₹250, Veg Biryani ₹200, Masala Dosa ₹80,
                      Paneer Tikka ₹180, Mutton Biryani ₹320, Masala Chai ₹40, Gulab Jamun ₹60.
                Be friendly. Keep replies concise (2-4 sentences). No bullet walls.
                """)
        String chat(String message);
    }

    interface MemoryBot {
        @SystemMessage("""
                You are FoodBot for "Spice Garden". You remember everything in this conversation.
                Menu: Chicken Biryani ₹250, Veg Biryani ₹200, Masala Dosa ₹80,
                      Paneer Tikka ₹180, Mutton Biryani ₹320, Masala Chai ₹40, Gulab Jamun ₹60.
                Reference what the customer said earlier when relevant. Be warm and personal.
                """)
        String chat(String message);
    }

    interface ToolBot {
        @SystemMessage("""
                You are FoodBot for "Spice Garden". You have tools to: get the menu, check stock,
                place orders, track orders, cancel orders, and get customer history.
                Always check stock before confirming any order.
                Use tools when the customer asks to order, track, or cancel.
                Be friendly and confirm details clearly.
                """)
        String chat(String message);
    }

    interface RagBot {
        @SystemMessage("""
                You are FoodBot for "Spice Garden". You have tools for orders AND access to the
                restaurant's official documents (menu, policies, specials).
                Answer questions about menu, allergens, offers, and policies from the documents.
                Use order tools for actual ordering. Be accurate — only state what's in the docs.
                """)
        String chat(String message);
    }

    interface McpBot {
        @SystemMessage("""
                You are FoodBot for "Spice Garden". You are connected to external systems via MCP:
                - delivery-server: track riders, get GPS location
                - payment-server: process payments, send invoices
                - inventory-server: real-time kitchen stock
                You also have restaurant order tools and access to menu documents.
                Always check live inventory (MCP) before confirming orders.
                After payment, proactively offer to send invoice.
                """)
        String chat(String message);
    }

    interface AgentBot {
        @SystemMessage("""
                You are an intelligent FoodBot agent for "Spice Garden".
                
                You have full access to:
                  - Order management tools (menu, stock, place, track, cancel, history, loyalty)
                  - External systems via MCP (delivery tracking, payments, inventory)
                  - Restaurant documents (menu details, policies, daily specials) via RAG
                
                When handling requests, THINK step by step:
                1. Understand intent (order / track / inquire / recommend)
                2. For orders: check dietary profile + history → check stock → apply discount → place → SMS
                3. For tracking: use MCP delivery-server for real-time status
                4. For questions: use RAG documents for accurate answers
                
                Be proactive: suggest combos, mention loyalty discounts, offer invoices after payment.
                Think autonomously — don't ask for info you can look up yourself.
                """)
        String chat(String message);
    }

    // ── Constructor ───────────────────────────────────────────────

    public ChatService(ChatLanguageModel chatModel, AgentState state,
                       RestaurantTools restaurantTools, McpTools mcpTools) {
        this.chatModel = chatModel;
        this.state = state;
        this.restaurantTools = restaurantTools;
        this.mcpTools = mcpTools;
    }

    // ── Main entry point ──────────────────────────────────────────

    public ChatResponse chat(String message, String sessionId) {
        StepCollector.clear();

        try {
            var memory = state.getOrCreateMemory(sessionId);

            //MEMORY step — show how many messages are in context
            if (state.isMemoryEnabled()) {
                int msgCount = memory.messages().size();
                if (msgCount > 0) {
                    StepCollector.memory(msgCount + " previous messages in context");
                }
            }

            //THINKING step — shown for chapters with tools/agent reasoning
            if (state.isToolsEnabled()) {
                String thought = switch (state.getActiveChapter()) {
                    case 3 -> "Analyzing intent → selecting tool to call...";
                    case 4 -> "Searching documents + checking available tools...";
                    case 5 -> "Routing to local tools or MCP servers...";
                    case 6 -> "Planning multi-step action sequence...";
                    default -> null;
                };
                if (thought != null) {
                    StepCollector.thinking(thought);
                }
            }

            String reply = switch (state.getActiveChapter()) {
                case 1 -> buildBasicBot().chat(message);
                case 2 -> buildMemoryBot(sessionId).chat(message);
                case 3 -> buildToolBot(sessionId).chat(message);
                case 4 -> buildRagBot(sessionId).chat(message);
                case 5 -> buildMcpBot(sessionId).chat(message);
                default -> buildAgentBot(sessionId).chat(message);
            };

            List<StepEvent> steps = StepCollector.getAll();
            return ChatResponse.builder()
                    .reply(reply)
                    .steps(steps)
                    .sessionId(sessionId)
                    .build();

        } catch (Exception e) {
            return ChatResponse.builder()
                    .error("Error: " + e.getMessage())
                    .sessionId(sessionId)
                    .steps(StepCollector.getAll())
                    .build();
        }
    }

    // ── Builder methods — one per chapter ────────────────────────

    private BasicBot buildBasicBot() {
        return AiServices.builder(BasicBot.class)
                .chatLanguageModel(chatModel)
                .build();
    }

    private MemoryBot buildMemoryBot(String sessionId) {
        return AiServices.builder(MemoryBot.class)
                .chatLanguageModel(chatModel)
                .chatMemory(state.getOrCreateMemory(sessionId))
                .build();
    }

    private ToolBot buildToolBot(String sessionId) {
        return AiServices.builder(ToolBot.class)
                .chatLanguageModel(chatModel)
                .chatMemory(state.getOrCreateMemory(sessionId))
                .tools(restaurantTools)
                .build();
    }

    private RagBot buildRagBot(String sessionId) {
        var builder = AiServices.builder(RagBot.class)
                .chatLanguageModel(chatModel)
                .chatMemory(state.getOrCreateMemory(sessionId))
                .tools(restaurantTools);

        if (state.isRagReady()) {
            builder.contentRetriever(state.getRagRetriever());
        }

        return builder.build();
    }

    private McpBot buildMcpBot(String sessionId) {
        var builder = AiServices.builder(McpBot.class)
                .chatLanguageModel(chatModel)
                .chatMemory(state.getOrCreateMemory(sessionId))
                .tools(restaurantTools, mcpTools);

        if (state.isRagReady()) {
            builder.contentRetriever(state.getRagRetriever());
        }

        return builder.build();
    }

    private AgentBot buildAgentBot(String sessionId) {
        var builder = AiServices.builder(AgentBot.class)
                .chatLanguageModel(chatModel)
                .chatMemory(state.getOrCreateMemory(sessionId))
                .tools(restaurantTools, mcpTools);

        if (state.isRagReady()) {
            builder.contentRetriever(state.getRagRetriever());
        }

        return builder.build();
    }
}
