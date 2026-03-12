package com.demo.foodbot.config;

import com.demo.foodbot.model.StepEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Thread-local collector for capturing all "steps" during a single chat turn.
 * Tool calls, RAG retrievals, MCP calls all register here.
 * The controller reads this after the agent responds and sends everything to the UI.
 */
public class StepCollector {

    private StepCollector() {
        /* This utility class should not be instantiated */
    }

    private static final ThreadLocal<List<StepEvent>> STEPS =
            ThreadLocal.withInitial(ArrayList::new);

    public static void clear() {
        STEPS.get().clear();
        STEPS.remove();
    }

    public static List<StepEvent> getAll() {
        return new ArrayList<>(STEPS.get());
    }

    public static void toolCall(String toolName, String input) {
        STEPS.get().add(StepEvent.builder()
                .type("TOOL_CALL")
                .label(toolName + "()")
                .detail("Input: " + input)
                .icon("🔧")
                .build());
    }

    public static void toolResult(String toolName, String result) {
        STEPS.get().add(StepEvent.builder()
                .type("TOOL_RESULT")
                .label(toolName + " → result")
                .detail(result)
                .icon("📦")
                .build());
    }

    public static void ragRetrieved(int chunkCount, String preview) {
        STEPS.get().add(StepEvent.builder()
                .type("RAG")
                .label("RAG: " + chunkCount + " chunks retrieved")
                .detail("Preview: " + preview)
                .icon("📚")
                .build());
    }

    public static void mcpCall(String server, String tool, String input) {
        STEPS.get().add(StepEvent.builder()
                .type("MCP")
                .label("[MCP] " + server + " → " + tool)
                .detail("Input: " + input)
                .icon("🔌")
                .build());
    }

    public static void mcpResult(String server, String result) {
        STEPS.get().add(StepEvent.builder()
                .type("MCP_RESULT")
                .label("[MCP] " + server + " result")
                .detail(result)
                .icon("📡")
                .build());
    }

    public static void memory(String summary) {
        STEPS.get().add(StepEvent.builder()
                .type("MEMORY")
                .label("Memory: context loaded")
                .detail(summary)
                .icon("🧠")
                .build());
    }

    public static void thinking(String thought) {
        STEPS.get().add(StepEvent.builder()
                .type("THINKING")
                .label("Agent reasoning...")
                .detail(thought)
                .icon("💭")
                .build());
    }
}
