package com.ticketbooking.config;

import com.ticketbooking.service.RAGService;
import com.ticketbooking.service.TicketBookingAssistant;
import com.ticketbooking.tools.BookingTools;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class LangChain4jConfig {
    
    @Value("${langchain4j.open-ai.chat-model.api-key}")
    private String apiKey;
    
    @Value("${langchain4j.open-ai.chat-model.model-name:gpt-4}")
    private String modelName;
    
    @Value("${langchain4j.open-ai.chat-model.temperature:0.7}")
    private Double temperature;
    
    @Bean
    public ChatLanguageModel chatLanguageModel() {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(temperature)
                .timeout(Duration.ofSeconds(60))
                .logRequests(true)
                .logResponses(true)
                .build();
    }
    
    @Bean
    public RetrievalAugmentor retrievalAugmentor(RAGService ragService) {
        // Create content retriever using the embedding store
        EmbeddingStoreContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(ragService.getEmbeddingStore())
                .embeddingModel(ragService.getEmbeddingModel())
                .maxResults(3)
                .minScore(0.7)
                .build();
        
        // Create and return the retrieval augmentor
        return DefaultRetrievalAugmentor.builder()
                .contentRetriever(contentRetriever)
                .build();
    }
    
    @Bean
    public TicketBookingAssistant ticketBookingAssistant(
            ChatLanguageModel chatLanguageModel,
            BookingTools bookingTools,
            RetrievalAugmentor retrievalAugmentor) {
        
        return AiServices.builder(TicketBookingAssistant.class)
                .chatLanguageModel(chatLanguageModel)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .tools(bookingTools)  // Add tools for the AI to use
                .retrievalAugmentor(retrievalAugmentor)  // Add RAG capability
                .build();
    }
}
