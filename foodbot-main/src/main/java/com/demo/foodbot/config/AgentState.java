package com.demo.foodbot.config;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AgentState {

    private volatile int activeChapter = 1;
    private final Map<String, ChatMemory> memories = new ConcurrentHashMap<>();
    private volatile ContentRetriever ragRetriever = null;
    private volatile String ragDocumentName = null;
    private volatile int ragChunkCount = 0;
    private volatile boolean mcpConnected = false;
    private volatile String mcpServerUrl = null;

    // Getters
    public int getActiveChapter()           { return activeChapter; }
    public ContentRetriever getRagRetriever(){ return ragRetriever; }
    public String getRagDocumentName()      { return ragDocumentName; }
    public int getRagChunkCount()           { return ragChunkCount; }
    public boolean isMcpConnected()         { return mcpConnected; }
    public String getMcpServerUrl()         { return mcpServerUrl; }

    // Setters
    public void setActiveChapter(int v)     { this.activeChapter = v; }
    public void setMcpConnected(boolean v)  { this.mcpConnected = v; }
    public void setMcpServerUrl(String v)   { this.mcpServerUrl = v; }

    // ── Memory management ─────────────────────────────────

    public ChatMemory getOrCreateMemory(String sessionId) {
        return memories.computeIfAbsent(sessionId,
                id -> MessageWindowChatMemory.withMaxMessages(30));
    }

    public void clearMemory(String sessionId) {
        memories.remove(sessionId);
    }

    public void clearAllMemory() {
        memories.clear();
    }

    // ── RAG ───────────────────────────────────────────────

    public boolean isRagReady() {
        return ragRetriever != null;
    }

    public void setRagReady(ContentRetriever retriever, String docName, int chunkCount) {
        this.ragRetriever = retriever;
        this.ragDocumentName = docName;
        this.ragChunkCount = chunkCount;
    }

    public void clearRag() {
        this.ragRetriever = null;
        this.ragDocumentName = null;
        this.ragChunkCount = 0;
    }

    // ── Feature flags per chapter ─────────────────────────

    public boolean isMemoryEnabled() { return activeChapter >= 2; }
    public boolean isToolsEnabled()  { return activeChapter >= 3; }
    public boolean isRagEnabled()    { return activeChapter >= 4; }
    public boolean isMcpEnabled()    { return activeChapter >= 5; }
    public boolean isAgentMode()     { return activeChapter >= 6; }
}
