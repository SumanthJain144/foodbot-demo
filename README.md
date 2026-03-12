# 🍕 FoodBot — LangChain4j Live Demo

A storytelling demo app for a 30-minute tech talk.
Two Spring Boot projects, full-screen chat UI, no restarts during demo.

---

## Projects

| Project | Port | Purpose |
|---|---|---|
| `foodbot-main` | 8080 | Main chat app + UI |
| `foodbot-mcp-servers` | 8081 | Simulated MCP servers (Delivery, Payment, Inventory) |

---

## Setup

### 1. Set your OpenAI API key
```bash
export OPENAI_API_KEY=sk-...
```

Or in IntelliJ: Run → Edit Configurations → Environment Variables → add `OPENAI_API_KEY`

### 2. Run both projects in IntelliJ

Open both projects. Run each `main()`:
- `FoodBotApplication` (port 8080)
- `McpServersApplication` (port 8081)

### 3. Open the UI
```
http://localhost:8080
```

---

## Demo Flow

Switch chapters from the **left panel** — no restart, no config change needed.

| Chapter | Click | What to show |
|---|---|---|
| 1 | CH 1 | Basic chat — bot replies, ask a follow-up about "first dish" → it forgets |
| 2 | CH 2 | Introduce yourself → ask follow-up → bot remembers |
| 3 | CH 3 | "Order Chicken Biryani for Priya" → watch 🔧 tool badges appear |
| 4 | CH 4 | Upload `spice-garden-menu.txt` → ask about allergens, daily specials |
| 5 | CH 5 | "Pay ₹250 via UPI for ORD-001" → watch 🔌 MCP badges fire to :8081 |
| 6 | CH 6 | "I'm Deepa, order my usual. Phone: 9876543210" → watch full agent flow |

### RAG document
Use the included `spice-garden-menu.txt` (accessible at http://localhost:8080/spice-garden-menu.txt)
or upload any `.txt` or `.pdf`.

### Step badges
Every tool call, MCP call, and RAG retrieval appears as a **clickable badge** above the bot reply.
Click any badge to expand the detail. Great for explaining what happened under the hood.

---

## LangChain4j features shown

| Feature | Chapter | Code location |
|---|---|---|
| `ChatLanguageModel` | 1 | `ChatService.buildBasicBot()` |
| `AiServices` | 1 | Every chapter |
| `@SystemMessage` | 1 | Interface annotations |
| `MessageWindowChatMemory` | 2 | `ChatService.buildMemoryBot()` |
| `@Tool` | 3 | `RestaurantTools.java` |
| `EmbeddingModel` (local) | 4 | `RagService.java` |
| `InMemoryEmbeddingStore` | 4 | `RagService.java` |
| `EmbeddingStoreContentRetriever` | 4 | `RagService.java` |
| `.contentRetriever()` | 4 | `ChatService.buildRagBot()` |
| MCP (via HTTP tools) | 5 | `McpTools.java` |
| Agentic multi-step | 6 | `ChatService.buildAgentBot()` |

---

## Architecture

```
Browser → GET  http://localhost:8080        (UI)
        → POST http://localhost:8080/api/chat
        → POST http://localhost:8080/api/settings/chapter
        → POST http://localhost:8080/api/rag/upload

Main App → POST http://localhost:8081/api/delivery/track/{id}
         → POST http://localhost:8081/api/payment/process
         → GET  http://localhost:8081/api/inventory/{item}
```
