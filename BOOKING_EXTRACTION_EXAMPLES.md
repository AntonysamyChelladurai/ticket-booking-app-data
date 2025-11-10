# Booking Information Extraction Examples

This document shows how the AI assistant extracts structured booking information from natural language user messages using Langchain4j.

## How It Works

The `TicketBookingAssistant.extractBookingInfo()` method uses GPT-4 to parse natural language and extract:
- **eventName**: Name of the event
- **numberOfTickets**: Number of tickets to book
- **customerName**: Customer's full name
- **customerEmail**: Customer's email address

## Example 1: Complete Information

### User Message:
```
"Book 2 tickets for John Doe, email john.doe@example.com"
```

### Extracted JSON:
```json
{
  "eventName": null,
  "numberOfTickets": 2,
  "customerName": "John Doe",
  "customerEmail": "john.doe@example.com"
}
```

### Result:
✅ **Success** - All required information extracted
- Event ID will come from the endpoint path `/api/ai/book/{eventId}`
- Booking proceeds automatically

---

## Example 2: Detailed Request

### User Message:
```
"I need 3 tickets for the Rock Concert. My name is Sarah Johnson and you can reach me at sarah.j@gmail.com"
```

### Extracted JSON:
```json
{
  "eventName": "Rock Concert",
  "numberOfTickets": 3,
  "customerName": "Sarah Johnson",
  "customerEmail": "sarah.j@gmail.com"
}
```

### Result:
✅ **Success** - Complete information with event name
- AI can validate the event name matches the event ID
- All booking details present

---

## Example 3: Casual Phrasing

### User Message:
```
"Hey, can you get me 4 tickets? Name's Mike Wilson, email mike.wilson@yahoo.com"
```

### Extracted JSON:
```json
{
  "eventName": null,
  "numberOfTickets": 4,
  "customerName": "Mike Wilson",
  "customerEmail": "mike.wilson@yahoo.com"
}
```

### Result:
✅ **Success** - Handles casual language
- AI understands informal phrasing
- Extracts all necessary details

---

## Example 4: Formal Request

### User Message:
```
"I would like to book five tickets for the Summer Music Festival. Customer name: Emily Rodriguez. Email address: emily.rodriguez@company.com"
```

### Extracted JSON:
```json
{
  "eventName": "Summer Music Festival",
  "numberOfTickets": 5,
  "customerName": "Emily Rodriguez",
  "customerEmail": "emily.rodriguez@company.com"
}
```

### Result:
✅ **Success** - Formal language processed correctly
- Handles structured format
- Extracts event name accurately

---

## Example 5: Different Word Order

### User Message:
```
"For David Lee (david.lee@email.com), please book 1 ticket"
```

### Extracted JSON:
```json
{
  "eventName": null,
  "numberOfTickets": 1,
  "customerName": "David Lee",
  "customerEmail": "david.lee@email.com"
}
```

### Result:
✅ **Success** - Order doesn't matter
- AI understands context regardless of order
- All details captured

---

## Example 6: Missing Information

### User Message:
```
"Book 2 tickets please"
```

### Extracted JSON:
```json
{
  "eventName": null,
  "numberOfTickets": 2,
  "customerName": null,
  "customerEmail": null
}
```

### Result:
❌ **Error** - Missing required information
- Application will throw error: "Customer name is required"
- User will be prompted to provide missing details

---

## Example 7: Only Name Provided

### User Message:
```
"I want tickets for Tom Brown"
```

### Extracted JSON:
```json
{
  "eventName": null,
  "numberOfTickets": null,
  "customerName": "Tom Brown",
  "customerEmail": null
}
```

### Result:
❌ **Error** - Missing email and ticket count
- Application sets default numberOfTickets to 1
- Still missing email (required)

---

## Example 8: Complex Message

### User Message:
```
"Hi! I'm planning to attend the NBA Finals Game with my family. We need 6 tickets total. My name is Jennifer Martinez and my email is jennifer.m@example.org. Looking forward to it!"
```

### Extracted JSON:
```json
{
  "eventName": "NBA Finals Game",
  "numberOfTickets": 6,
  "customerName": "Jennifer Martinez",
  "customerEmail": "jennifer.m@example.org"
}
```

### Result:
✅ **Success** - Handles verbose messages
- AI ignores unnecessary text
- Focuses on key information

---

## Example 9: Multiple Email Formats

### User Message:
```
"Book 3 tickets for Robert Chen, contact: robert_chen123@domain.co.uk"
```

### Extracted JSON:
```json
{
  "eventName": null,
  "numberOfTickets": 3,
  "customerName": "Robert Chen",
  "customerEmail": "robert_chen123@domain.co.uk"
}
```

### Result:
✅ **Success** - Handles various email formats
- Recognizes different email patterns
- Validates email format

---

## Example 10: Spelled Out Numbers

### User Message:
```
"Please book four tickets. Name: Lisa Anderson. Email: lisa.anderson@mail.com"
```

### Extracted JSON:
```json
{
  "eventName": null,
  "numberOfTickets": 4,
  "customerName": "Lisa Anderson",
  "customerEmail": "lisa.anderson@mail.com"
}
```

### Result:
✅ **Success** - Converts spelled numbers
- AI understands "four" = 4
- Numeric conversion automatic

---

## Testing with cURL

### Test Extraction Endpoint

You can test the booking extraction with a complete flow:

```bash
# Step 1: Find event ID
curl -X GET http://localhost:8080/api/events

# Step 2: Book using natural language (replace {eventId} with actual ID)
curl -X POST http://localhost:8080/api/ai/book/1 \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Book 2 tickets for Alice Johnson, email alice@example.com"
  }'
```

### Expected Success Response:
```json
{
  "bookingId": 1,
  "bookingReference": "BK-A1B2C3D4",
  "eventName": "Rock Concert: The Legends",
  "venue": "Madison Square Garden",
  "eventDate": "2025-11-23T19:00:00",
  "customerName": "Alice Johnson",
  "customerEmail": "alice@example.com",
  "numberOfTickets": 2,
  "totalAmount": 240.00,
  "bookingDate": "2025-11-08T12:30:00",
  "status": "CONFIRMED",
  "message": "Booking confirmed"
}
```

### Expected Error Response (Missing Info):
```json
{
  "timestamp": "2025-11-08T12:30:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Failed to process booking: Customer email is required"
}
```

---

## How the Code Works

### AIBookingService.java - processNaturalLanguageBooking()

```java
public BookingResponse processNaturalLanguageBooking(String userMessage, Long eventId) {
    // 1. Call AI to extract information
    String extractedInfo = assistant.extractBookingInfo(userMessage);
    
    // 2. Parse JSON response
    JsonNode infoNode = objectMapper.readTree(extractedInfo);
    
    // 3. Create booking request
    BookingRequest request = new BookingRequest();
    request.setEventId(eventId);
    
    // 4. Extract numberOfTickets (default to 1 if missing)
    if (infoNode.has("numberOfTickets") && !infoNode.get("numberOfTickets").isNull()) {
        request.setNumberOfTickets(infoNode.get("numberOfTickets").asInt());
    } else {
        request.setNumberOfTickets(1);
    }
    
    // 5. Extract customerName (required)
    if (infoNode.has("customerName") && !infoNode.get("customerName").isNull()) {
        request.setCustomerName(infoNode.get("customerName").asText());
    } else {
        throw new RuntimeException("Customer name is required");
    }
    
    // 6. Extract customerEmail (required)
    if (infoNode.has("customerEmail") && !infoNode.get("customerEmail").isNull()) {
        request.setCustomerEmail(infoNode.get("customerEmail").asText());
    } else {
        throw new RuntimeException("Customer email is required");
    }
    
    // 7. Create the booking
    return bookingService.createBooking(request);
}
```

### TicketBookingAssistant.java - extractBookingInfo()

```java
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
```

---

## Best Practices

### ✅ Good User Messages

1. **Clear and Complete:**
   ```
   "Book 2 tickets for John Doe, email john@example.com"
   ```

2. **Natural Language:**
   ```
   "I need 3 tickets. My name is Sarah and my email is sarah@email.com"
   ```

3. **All Information Included:**
   ```
   "Please reserve 4 tickets for Mike Wilson (mike.w@domain.com)"
   ```

### ❌ Problematic Messages

1. **Too Vague:**
   ```
   "I want tickets"
   ```
   Missing: name, email, quantity

2. **Missing Contact Info:**
   ```
   "Book 2 tickets for John"
   ```
   Missing: email address

3. **Ambiguous:**
   ```
   "Get me some for the concert"
   ```
   Missing: all required information

---

## Error Handling

The application provides clear error messages:

| Error | Message |
|-------|---------|
| Missing name | "Customer name is required" |
| Missing email | "Customer email is required" |
| Invalid email | Bean validation will catch invalid format |
| Too many tickets | "Maximum 10 tickets can be booked at once" |
| No seats available | "Not enough seats available. Available: X" |

---

## Tips for Users

1. **Include all three key details:**
   - Number of tickets
   - Full name
   - Email address

2. **Be clear but natural:**
   - "Book 2 tickets for Alice Johnson at alice@email.com" ✅
   - Natural language works great!

3. **Don't worry about order:**
   - AI understands context
   - "For bob@email.com, book 3 tickets under Bob Smith" works fine

4. **Verify event ID:**
   - Make sure you're booking for the correct event
   - Event ID is in the URL: `/api/ai/book/{eventId}`

---

## Summary

The AI-powered booking extraction:
- ✅ Understands natural language
- ✅ Handles various phrasings and formats
- ✅ Extracts structured data from casual text
- ✅ Provides clear error messages
- ✅ Makes booking process conversational and user-friendly

The Langchain4j integration with GPT-4 makes ticket booking as simple as having a conversation!
