# RAG and Tools Features Guide

## Overview

This ticket booking application now includes two powerful AI capabilities:

1. **RAG (Retrieval-Augmented Generation)** - AI can retrieve and use information from a knowledge base
2. **Tools** - AI can call functions to perform actions like searching events and booking tickets

## RAG (Retrieval-Augmented Generation)

### What is RAG?

RAG enhances the AI's responses by allowing it to:
- Search through a knowledge base of documents
- Retrieve relevant information based on semantic similarity
- Use that information to provide accurate, context-aware answers

### How It Works

```
User Question
    ↓
Query Embedding (convert to vector)
    ↓
Search Knowledge Base (semantic similarity)
    ↓
Retrieve Relevant Passages
    ↓
Combine with User Question
    ↓
Send to AI Model
    ↓
Enhanced Response
```

### Knowledge Base Content

The system includes information about:
- **Booking Policies**: How to book, cancel, payment info
- **Event Categories**: Detailed descriptions of CONCERT, SPORTS, THEATER, etc.
- **FAQs**: Common questions and answers
- **System Features**: Capabilities and best practices

### Example RAG Usage

**User**: "What's your cancellation policy?"

**Without RAG**: AI might make up an answer or say it doesn't know

**With RAG**: 
1. System retrieves relevant section from knowledge base
2. Finds: "Bookings can be cancelled using the booking reference number. Cancelled bookings will restore seats..."
3. AI uses this information to provide accurate answer

### Technical Implementation

```java
// RAG Service initializes at startup
@PostConstruct
public void initialize() {
    // Load embedding model (local, no API needed)
    embeddingModel = new AllMiniLmL6V2EmbeddingModel();
    
    // Create in-memory vector store
    embeddingStore = new InMemoryEmbeddingStore<>();
    
    // Load and embed knowledge base
    loadKnowledgeBase();
}

// Retrieve context for queries
public String retrieveContext(String query) {
    // Convert query to embedding
    Embedding queryEmbedding = embeddingModel.embed(query).content();
    
    // Find similar content in knowledge base
    List<EmbeddingMatch<TextSegment>> matches = 
        embeddingStore.findRelevant(queryEmbedding, 3, 0.7);
    
    // Return relevant passages
    return combineMatches(matches);
}
```

### Configuration

```java
@Bean
public RetrievalAugmentor retrievalAugmentor(RAGService ragService) {
    EmbeddingStoreContentRetriever contentRetriever = 
        EmbeddingStoreContentRetriever.builder()
            .embeddingStore(ragService.getEmbeddingStore())
            .embeddingModel(ragService.getEmbeddingModel())
            .maxResults(3)      // Return top 3 matches
            .minScore(0.7)      // Minimum similarity score
            .build();
    
    return DefaultRetrievalAugmentor.builder()
            .contentRetriever(contentRetriever)
            .build();
}
```

---

## Tools

### What are Tools?

Tools are functions that the AI can automatically call to:
- **Get Information**: Search events, check availability
- **Perform Actions**: Book tickets, cancel bookings
- **Retrieve Data**: Get booking details, customer history

### Available Tools

#### 1. Event Search Tools

**searchEventsByName**
```java
@Tool("Search for events by name. Returns a list of events matching the search term.")
public String searchEventsByName(String searchTerm)
```

**getEventsByCategory**
```java
@Tool("Get all events in a specific category (CONCERT, SPORTS, THEATER, CONFERENCE, FESTIVAL)")
public String getEventsByCategory(String category)
```

**getUpcomingEvents**
```java
@Tool("Get all upcoming events in the next 3 months")
public String getUpcomingEvents()
```

**getAvailableEvents**
```java
@Tool("Get all events with available seats")
public String getAvailableEvents()
```

**searchEventsByVenue**
```java
@Tool("Search events by venue name")
public String searchEventsByVenue(String venue)
```

#### 2. Event Information Tools

**getEventDetails**
```java
@Tool("Get detailed information about a specific event by ID")
public String getEventDetails(Long eventId)
```

**checkSeatAvailability**
```java
@Tool("Check seat availability for a specific event")
public String checkSeatAvailability(Long eventId)
```

#### 3. Booking Tools

**bookTickets**
```java
@Tool("Book tickets for an event. Requires eventId, customerName, customerEmail, and numberOfTickets")
public String bookTickets(Long eventId, String customerName, String customerEmail, int numberOfTickets)
```

**getBookingByReference**
```java
@Tool("Get booking details by booking reference number")
public String getBookingByReference(String bookingReference)
```

**getBookingsByEmail**
```java
@Tool("Get all bookings for a customer email address")
public String getBookingsByEmail(String email)
```

**cancelBooking**
```java
@Tool("Cancel a booking by booking reference number")
public String cancelBooking(String bookingReference)
```

### How Tools Work

```
User: "Show me all concerts"
    ↓
AI analyzes request
    ↓
AI decides to call: getEventsByCategory("CONCERT")
    ↓
Tool executes and returns results
    ↓
AI formats response for user
    ↓
"I found 3 concerts for you..."
```

### Example Tool Usage

#### Example 1: Search and Book

**User**: "I want to book 2 tickets for a rock concert. My name is John Doe and email is john@example.com"

**AI Process**:
1. Calls `getEventsByCategory("CONCERT")` - finds rock concerts
2. Presents options to user
3. User selects event
4. Calls `bookTickets(eventId, "John Doe", "john@example.com", 2)`
5. Returns confirmation

#### Example 2: Check Availability

**User**: "How many seats are left for event ID 1?"

**AI Process**:
1. Calls `checkSeatAvailability(1)`
2. Tool returns: "Event 'Rock Concert' has 4998 seats available out of 5000 total"
3. AI presents this to user in friendly format

#### Example 3: Manage Booking

**User**: "Cancel my booking BK-A1B2C3D4"

**AI Process**:
1. Calls `cancelBooking("BK-A1B2C3D4")`
2. Tool cancels booking and restores seats
3. Returns confirmation to user

### Technical Implementation

```java
@Component
public class BookingTools {
    
    private final EventService eventService;
    private final BookingService bookingService;
    
    @Tool("Search for events by name")
    public String searchEventsByName(String searchTerm) {
        List<Event> events = eventService.searchEventsByName(searchTerm);
        return formatEventsResponse(events);
    }
    
    // AI can now call this automatically!
}
```

### Configuration

```java
@Bean
public TicketBookingAssistant ticketBookingAssistant(
        ChatLanguageModel chatLanguageModel,
        BookingTools bookingTools,          // Inject tools
        RetrievalAugmentor retrievalAugmentor) {  // Inject RAG
    
    return AiServices.builder(TicketBookingAssistant.class)
            .chatLanguageModel(chatLanguageModel)
            .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
            .tools(bookingTools)              // Add tools
            .retrievalAugmentor(retrievalAugmentor)  // Add RAG
            .build();
}
```

---

## Combined Power: RAG + Tools

### How They Work Together

1. **User asks a question**
2. **RAG** retrieves relevant knowledge base content
3. **AI** uses knowledge + tools to formulate response
4. **Tools** fetch real-time data or perform actions
5. **AI** combines everything into coherent answer

### Example: Complex Query

**User**: "What are your booking policies and show me all available concerts"

**Process**:
1. **RAG** retrieves booking policy from knowledge base
2. **Tool** `getEventsByCategory("CONCERT")` gets current concerts
3. **Tool** filters for `getAvailableEvents()` to show only available
4. **AI** combines policy info + event list into response

**Response**:
```
Here's our booking policy:
- You can book 1-10 tickets per booking
- Payment is processed immediately
- Cancellations restore seats to inventory

Available concerts:
1. Rock Concert at Madison Square Garden - $120 (4998 seats)
2. Classical Symphony at Carnegie Hall - $95 (2500 seats)

Would you like to book tickets for any of these?
```

---

## Testing RAG and Tools

### Test RAG (Knowledge Base Queries)

```bash
# Ask about policies
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is your cancellation policy?"}'

# Ask about features
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "How many tickets can I book at once?"}'

# Ask about event categories
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What types of events do you have?"}'
```

### Test Tools (Automated Actions)

```bash
# AI will automatically call searchEventsByName tool
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Show me all rock concerts"}'

# AI will call checkSeatAvailability tool
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "How many seats are available for event 1?"}'

# AI will call getUpcomingEvents tool
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What events are happening soon?"}'

# AI will call bookTickets tool
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Book 2 tickets for event 1, name John Doe, email john@example.com"}'
```

### Test Combined RAG + Tools

```bash
# Combines policy info (RAG) with real data (Tools)
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What are your booking policies and show me available sports events?"}'
```

---

## Advantages of RAG + Tools

### Benefits of RAG

✅ **Accurate Information**: No hallucinations about policies
✅ **Up-to-date Knowledge**: Update knowledge base without retraining
✅ **Source Grounding**: Responses based on actual documents
✅ **Domain Expertise**: Instant access to company knowledge

### Benefits of Tools

✅ **Real-time Data**: Always current event and booking info
✅ **Action Capability**: Can book, cancel, search automatically
✅ **Reduced Errors**: Uses actual system data, not AI predictions
✅ **Consistency**: Same logic as regular API calls

### Combined Benefits

✅ **Intelligent Automation**: AI knows WHAT to do (RAG) and HOW to do it (Tools)
✅ **Enhanced UX**: Users can ask anything naturally
✅ **Reduced Support Load**: AI handles complex multi-step queries
✅ **Trustworthy**: Answers grounded in facts + real data

---

## Architecture Diagram

```
┌─────────────────────────────────────────────────┐
│              User Query                          │
└────────────────┬────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────┐
│         TicketBookingAssistant                   │
│         (Langchain4j AI Service)                 │
└────────┬───────────────────────┬─────────────────┘
         │                       │
         ▼                       ▼
┌──────────────────┐    ┌──────────────────┐
│   RAG Service    │    │  BookingTools    │
│                  │    │                  │
│ - Knowledge Base │    │ - searchEvents   │
│ - Embeddings     │    │ - bookTickets    │
│ - Vector Search  │    │ - checkAvail     │
└────────┬─────────┘    └────────┬─────────┘
         │                       │
         │                       ▼
         │              ┌──────────────────┐
         │              │  Event Service   │
         │              │  Booking Service │
         │              └────────┬─────────┘
         │                       │
         │                       ▼
         │              ┌──────────────────┐
         │              │    Database      │
         │              └──────────────────┘
         │
         ▼
┌──────────────────┐
│   GPT-4 Model    │
│  (with context)  │
└──────────────────┘
```

---

## Performance Considerations

### Embedding Model

- Uses **AllMiniLmL6V2** - local, fast, no API calls
- Embeddings generated once at startup
- In-memory storage for instant retrieval

### Tool Execution

- Direct database queries
- No additional API calls
- Millisecond response times

### Optimization Tips

1. **Knowledge Base Size**: Keep documents focused and relevant
2. **Chunk Size**: 300 characters with 50 overlap works well
3. **Max Results**: Retrieve top 3 most relevant passages
4. **Min Score**: 0.7 similarity threshold filters noise

---

## Best Practices

### For RAG

1. **Update Knowledge Base**: Keep policies and FAQs current
2. **Clear Writing**: Well-structured documents work better
3. **Semantic Chunks**: Split on natural boundaries (paragraphs, sections)
4. **Regular Review**: Check what queries aren't finding good matches

### For Tools

1. **Descriptive Names**: Clear tool names help AI choose correctly
2. **Good Descriptions**: Tool annotations guide AI usage
3. **Error Handling**: Tools should return helpful error messages
4. **Logging**: Monitor which tools are called most

### For Integration

1. **System Messages**: Guide AI on when to use RAG vs Tools
2. **Context Limits**: Balance knowledge retrieval with conversation history
3. **Testing**: Verify RAG + Tools work together smoothly
4. **Monitoring**: Track accuracy and user satisfaction

---

## Summary

The addition of **RAG** and **Tools** transforms the ticket booking assistant into an intelligent agent that:

- 📚 **Knows** company policies and procedures (RAG)
- 🔧 **Acts** on user requests (Tools)
- 🧠 **Thinks** about how to combine knowledge and actions
- 💬 **Communicates** naturally with users

This creates a powerful, autonomous assistant that can handle complex queries end-to-end!
