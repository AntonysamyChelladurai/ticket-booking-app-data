package com.ticketbooking.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketbooking.dto.BookingRequest;
import com.ticketbooking.dto.BookingResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIBookingService {
    
    private final TicketBookingAssistant assistant;
    private final BookingService bookingService;
    private final RAGService ragService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Process natural language query for ticket booking
     * Now enhanced with RAG and Tools:
     * - AI can automatically call tools to search events, book tickets, etc.
     * - AI uses knowledge base to answer policy questions
     */
    public String processNaturalLanguageQuery(String userQuery) {
        try {
            log.info("Processing natural language query with RAG and Tools: {}", userQuery);
            
            // Retrieve relevant context from knowledge base
            String context = ragService.retrieveContext(userQuery);
            
            // Build enhanced query with context
            String enhancedQuery = userQuery;
            if (!context.isEmpty()) {
                log.debug("Found relevant context from knowledge base");
                enhancedQuery = context + "\n\nUser question: " + userQuery;
            }
            
            // AI will automatically:
            // 1. Use relevant context from RAG
            // 2. Call appropriate tools if needed (search, book, etc.)
            // 3. Generate helpful response
            String response = assistant.chat(enhancedQuery);
            
            return response;
            
        } catch (Exception e) {
            log.error("Error processing query", e);
            return "I apologize, but I encountered an error processing your request. Please try again or contact support.";
        }
    }
    
    /**
     * Process booking request using natural language
     * Simplified as AI can now use the bookTickets tool directly
     */
    public BookingResponse processNaturalLanguageBooking(String userMessage, Long eventId) {
        try {
            log.info("Processing natural language booking: {}", userMessage);
            
            // Extract booking information from natural language
            String extractedInfo = assistant.extractBookingInfo(userMessage);
            log.debug("Extracted booking info: {}", extractedInfo);
            
            JsonNode infoNode = objectMapper.readTree(extractedInfo);
            
            // Create booking request
            BookingRequest request = new BookingRequest();
            request.setEventId(eventId);
            
            if (infoNode.has("numberOfTickets") && !infoNode.get("numberOfTickets").isNull()) {
                request.setNumberOfTickets(infoNode.get("numberOfTickets").asInt());
            } else {
                request.setNumberOfTickets(1); // Default
            }
            
            if (infoNode.has("customerName") && !infoNode.get("customerName").isNull()) {
                request.setCustomerName(infoNode.get("customerName").asText());
            } else {
                throw new RuntimeException("Customer name is required");
            }
            
            if (infoNode.has("customerEmail") && !infoNode.get("customerEmail").isNull()) {
                request.setCustomerEmail(infoNode.get("customerEmail").asText());
            } else {
                throw new RuntimeException("Customer email is required");
            }
            
            // Create the booking
            return bookingService.createBooking(request);
            
        } catch (Exception e) {
            log.error("Error processing booking", e);
            throw new RuntimeException("Failed to process booking: " + e.getMessage());
        }
    }
    
    /**
     * Get AI-powered event recommendations
     * Now enhanced with tools and knowledge base
     */
    public String getEventRecommendations(String preferences) {
        log.info("Getting AI recommendations for preferences: {}", preferences);
        
        // AI will use tools to get available events and match with preferences
        String query = "Based on these preferences: " + preferences + 
                      "\n\nPlease recommend the best events and explain why they match the preferences. " +
                      "Use the available tools to search for relevant events.";
        
        return assistant.chat(query);
    }
}
