package com.ticketbooking.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 * AI Assistant for ticket booking using Langchain4j with Tools and RAG
 * This interface will be automatically implemented by Langchain4j
 * 
 * The assistant now has access to:
 * - Tools: Functions to search events, book tickets, check availability, etc.
 * - RAG: Knowledge base about booking policies, FAQs, and system features
 */
public interface TicketBookingAssistant {
    
    @SystemMessage("""
        You are a helpful and knowledgeable ticket booking assistant with access to:
        
        1. TOOLS - You can call various functions to:
           - Search for events by name, category, venue
           - Get event details and check availability
           - Book tickets for customers
           - Retrieve and cancel bookings
           - Get upcoming and available events
        
        2. KNOWLEDGE BASE - You have access to information about:
           - Booking policies and procedures
           - Event categories and types
           - Frequently asked questions
           - System features and capabilities
        
        When helping users:
        - Use tools proactively to get real-time information
        - Refer to the knowledge base for policies and procedures
        - Be friendly, clear, and helpful
        - Always confirm important details before booking
        - Provide booking references and confirmation details
        
        If a user asks to book tickets, use the bookTickets tool with the required parameters.
        If a user asks about policies or how things work, use the knowledge base information.
        If a user wants to search for events, use the appropriate search tool.
        """)
    @UserMessage("{{userMessage}}")
    String chat(@V("userMessage") String userMessage);
    
    @SystemMessage("""
        Extract booking information from the user's message.
        Return a JSON object with the following fields:
        - eventName: string (name of the event)
        - numberOfTickets: integer (number of tickets to book)
        - customerName: string (customer's name)
        - customerEmail: string (customer's email)
        
        If any field is not mentioned, set it to null.
        Return ONLY the JSON object, no additional text.
        """)
    @UserMessage("{{userMessage}}")
    String extractBookingInfo(@V("userMessage") String userMessage);
}
