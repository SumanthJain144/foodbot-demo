package com.demo.foodbot.controller;

import com.demo.foodbot.config.AgentState;
import com.demo.foodbot.model.*;
import com.demo.foodbot.service.ChatService;
import com.demo.foodbot.service.McpTools;
import com.demo.foodbot.service.RagService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;
    private final RagService ragService;
    private final AgentState state;
    private final McpTools mcpTools;

    public ChatController(ChatService chatService, RagService ragService,
                          AgentState state, McpTools mcpTools) {
        this.chatService = chatService;
        this.ragService = ragService;
        this.state = state;
        this.mcpTools = mcpTools;
    }

    // ── Chat ──────────────────────────────────────────────────────

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        String sessionId = (request.sessionId() == null || request.sessionId().isBlank())
                ? UUID.randomUUID().toString()
                : request.sessionId();

        ChatResponse response = chatService.chat(request.message(), sessionId);
        return ResponseEntity.ok(response);
    }

    // ── Settings ──────────────────────────────────────────────────

    @PostMapping("/settings/chapter")
    public ResponseEntity<StatusResponse> setChapter(@RequestBody ChapterSettingsRequest req) {
        int chapter = Math.max(1, Math.min(6, req.chapter()));
        state.setActiveChapter(chapter);
        state.clearAllMemory(); // fresh memory when switching chapters
        return ResponseEntity.ok(buildStatus());
    }

    @PostMapping("/settings/clear-memory")
    public ResponseEntity<StatusResponse> clearMemory() {
        state.clearAllMemory();
        return ResponseEntity.ok(buildStatus());
    }

    // ── RAG ───────────────────────────────────────────────────────

    @PostMapping("/rag/upload")
    public ResponseEntity<RagUploadResponse> uploadDocument(
            @RequestParam("file") MultipartFile file) {
        try {
            RagUploadResponse response = ragService.ingest(file);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    RagUploadResponse.builder()
                            .success(false)
                            .message("Upload failed: " + e.getMessage())
                            .build());
        }
    }

    @DeleteMapping("/rag")
    public ResponseEntity<StatusResponse> clearRag() {
        ragService.clearRag();
        return ResponseEntity.ok(buildStatus());
    }

    // ── Status ────────────────────────────────────────────────────

    @GetMapping("/status")
    public ResponseEntity<StatusResponse> getStatus() {
        return ResponseEntity.ok(buildStatus());
    }

    // ── Health (used by MCP connectivity check) ───────────────────

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    // ── Helpers ───────────────────────────────────────────────────

    private StatusResponse buildStatus() {
        boolean mcpReachable = mcpTools.isServerReachable();
        state.setMcpConnected(mcpReachable);

        List<String> features = new ArrayList<>();
        features.add("LLM Call");
        if (state.isMemoryEnabled()) features.add("Chat Memory");
        if (state.isToolsEnabled())  features.add("Tool Calling");
        if (state.isRagEnabled())    features.add("RAG");
        if (state.isMcpEnabled())    features.add("MCP");
        if (state.isAgentMode())     features.add("Agentic Workflow");

        return StatusResponse.builder()
                .activeChapter(state.getActiveChapter())
                .ragDocumentLoaded(state.isRagReady())
                .ragDocumentName(state.getRagDocumentName())
                .mcpConnected(mcpReachable)
                .mcpServerUrl(state.getMcpServerUrl())
                .enabledFeatures(features)
                .build();
    }
}
