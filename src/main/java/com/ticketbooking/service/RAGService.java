package com.ticketbooking.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * RAG (Retrieval-Augmented Generation) Service
 * Handles document embedding and retrieval for enhanced AI responses
 */
@Service
@Slf4j
public class RAGService {
    
    private EmbeddingModel embeddingModel;
    private EmbeddingStore<TextSegment> embeddingStore;
    private static final int MAX_RESULTS = 3;
    private static final double MIN_SCORE = 0.7;
    
    @PostConstruct
    public void initialize() {
        log.info("Initializing RAG service...");
        
        // Initialize embedding model (local, no API key needed)
        embeddingModel = new AllMiniLmL6V2EmbeddingModel();
        
        // Initialize in-memory embedding store
        embeddingStore = new InMemoryEmbeddingStore<>();
        
        // Load and embed knowledge base
        loadKnowledgeBase();
        
        log.info("RAG service initialized successfully");
    }
    
    private void loadKnowledgeBase() {
        try {
            log.info("Loading knowledge base documents...");
            
            // Load knowledge base document
            ClassPathResource resource = new ClassPathResource("knowledge-base.md");
            String content = new String(Files.readAllBytes(Path.of(resource.getURI())));
            
            // Parse document
            DocumentParser parser = new TextDocumentParser();
            Document document = Document.from(content);
            
            // Split document into chunks
            DocumentSplitter splitter = DocumentSplitters.recursive(
                    300,  // max chunk size in characters
                    50    // overlap between chunks
            );
            
            List<TextSegment> segments = splitter.split(document);
            log.info("Split document into {} segments", segments.size());
            
            // Embed and store segments
            for (TextSegment segment : segments) {
                Embedding embedding = embeddingModel.embed(segment).content();
                embeddingStore.add(embedding, segment);
            }
            
            log.info("Knowledge base loaded and embedded: {} segments", segments.size());
            
        } catch (IOException e) {
            log.error("Error loading knowledge base", e);
            throw new RuntimeException("Failed to load knowledge base", e);
        }
    }
    
    /**
     * Retrieve relevant context for a query using semantic search
     */
    public String retrieveContext(String query) {
        log.debug("Retrieving context for query: {}", query);
        
        // Embed the query
        Embedding queryEmbedding = embeddingModel.embed(query).content();
        
        // Find relevant segments
        List<EmbeddingMatch<TextSegment>> matches = embeddingStore.findRelevant(
                queryEmbedding,
                MAX_RESULTS,
                MIN_SCORE
        );
        
        if (matches.isEmpty()) {
            log.debug("No relevant context found for query");
            return "";
        }
        
        // Combine relevant segments
        StringBuilder context = new StringBuilder("Relevant information from knowledge base:\n\n");
        for (EmbeddingMatch<TextSegment> match : matches) {
            context.append(match.embedded().text())
                   .append("\n\n");
            log.debug("Found relevant segment with score: {}", match.score());
        }
        
        return context.toString();
    }
    
    /**
     * Add new document to the knowledge base
     */
    public void addDocument(String content) {
        log.info("Adding new document to knowledge base");
        
        Document document = Document.from(content);
        DocumentSplitter splitter = DocumentSplitters.recursive(300, 50);
        List<TextSegment> segments = splitter.split(document);
        
        for (TextSegment segment : segments) {
            Embedding embedding = embeddingModel.embed(segment).content();
            embeddingStore.add(embedding, segment);
        }
        
        log.info("Added {} new segments to knowledge base", segments.size());
    }
    
    /**
     * Get embedding model for external use
     */
    public EmbeddingModel getEmbeddingModel() {
        return embeddingModel;
    }
    
    /**
     * Get embedding store for external use
     */
    public EmbeddingStore<TextSegment> getEmbeddingStore() {
        return embeddingStore;
    }
}
