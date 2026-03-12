package com.demo.foodbot.service;

import com.demo.foodbot.config.AgentState;
import com.demo.foodbot.model.RagUploadResponse;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

@Service
public class RagService {

    private final AgentState state;
    private final EmbeddingModel embeddingModel;

    public RagService(AgentState state,
                      @Value("${OPENAI_API_KEY:demo-key}") String apiKey) {
        this.state = state;
        // OpenAI embedding — no native libs, works on all platforms
        this.embeddingModel = OpenAiEmbeddingModel.builder()
                .apiKey(apiKey)
                .modelName("text-embedding-3-small")
                .build();
    }

    public RagUploadResponse ingest(MultipartFile file) throws Exception {
        String filename = file.getOriginalFilename();

        DocumentParser parser = new TextDocumentParser();

        Document document;
        try (InputStream is = file.getInputStream()) {
            document = parser.parse(is);
        }

        var splitter = DocumentSplitters.recursive(300, 50);

        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(splitter)
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();

        ingestor.ingest(document);

        var segments = splitter.split(document);
        int chunkCount = segments.size();

        ContentRetriever retriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(3)
                .minScore(0.55)
                .build();


        state.setRagReady(retriever, filename, chunkCount);

        return RagUploadResponse.builder()
                .success(true)
                .filename(filename)
                .chunksIndexed(chunkCount)
                .message("Document indexed! " + chunkCount + " chunks ready.")
                .build();
    }

    public void clearRag() {
        state.clearRag();
    }
}
