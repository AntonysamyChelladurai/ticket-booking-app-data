# RAG and Tools Examples

This document provides real-world examples of how RAG (Retrieval-Augmented Generation) and Tools work together in the ticket booking system.

---

## Example 1: Simple Tool Usage

### User Query
```
"Show me all concerts"
```

### AI Process

**Step 1**: AI analyzes the query
- Intent: Search for events
- Category: CONCERT

**Step 2**: AI calls tool
```java
Tool: getEventsByCategory("CONCERT")
```

**Step 3**: Tool returns data
```
ID: 1 | Rock Concert: The Legends
Venue: Madison Square Garden
Date: 2025-11-23T19:00:00
Category: CONCERT
Price: $120.00 per ticket
Available Seats: 4998 / 5000

ID: 6 | Classical Symphony Night
Venue: Carnegie Hall
Date: 2025-11-28T20:00:00
Category: CONCERT
Price: $95.00 per ticket
Available Seats: 2500 / 2500
```

**Step 4**: AI formats response
```
I found 2 concerts for you:

1. Rock Concert: The Legends at Madison Square Garden
   - Date: November 23, 2025 at 7:00 PM
   - Price: $120 per ticket
   - Available: 4,998 seats

2. Classical Symphony Night at Carnegie Hall
   - Date: November 28, 2025 at 8:00 PM
   - Price: $95 per ticket
   - Available: 2,500 seats

Would you like to book tickets for any of these events?
```

---

## Example 2: RAG Usage (Knowledge Base)

### User Query
```
"What is your cancellation policy?"
```

### AI Process

**Step 1**: RAG retrieves relevant content

Query Embedding → Vector Search → Knowledge Base

**Retrieved Context**:
```
Cancellation Policy
- Bookings can be cancelled using the booking reference number
- Cancelled bookings will restore seats to the available inventory
- Refund processing may take 5-7 business days
- You cannot cancel a booking that has already been cancelled
```

**Step 2**: AI uses context to answer

```
Our cancellation policy is:

✓ You can cancel any booking using your booking reference number
✓ Cancelled seats are automatically restored to available inventory
✓ Refunds are processed within 5-7 business days
✓ Already-cancelled bookings cannot be cancelled again

To cancel a booking, simply provide your booking reference number 
(format: BK-XXXXXXXX) and I can help you with that.
```

---

## Example 3: Combined RAG + Tools

### User Query
```
"How many tickets can I book at once and show me available sports events?"
```

### AI Process

**Step 1**: RAG retrieves booking policy
```
Retrieved from Knowledge Base:
"You can book a minimum of 1 ticket and a maximum of 10 tickets per booking."
```

**Step 2**: AI calls tool
```java
Tool: getEventsByCategory("SPORTS")
```

**Step 3**: Tool returns data
```
ID: 2 | NBA Finals Game 7
Venue: Staples Center
Available: 20,000 seats
Price: $250.00

ID: 8 | FIFA World Cup Qualifier
Venue: National Stadium
Available: 60,000 seats
Price: $150.00
```

**Step 4**: AI combines both sources

```
You can book between 1 and 10 tickets per booking.

Here are the available sports events:

🏀 NBA Finals Game 7
   Location: Staples Center
   Date: December 8, 2025
   Price: $250 per ticket
   Availability: 20,000 seats available

⚽ FIFA World Cup Qualifier
   Location: National Stadium
   Date: December 3, 2025
   Price: $150 per ticket
   Availability: 60,000 seats available

Would you like to book tickets for either event? Remember, you can 
book up to 10 tickets in a single booking.
```

---

## Example 4: Multi-Step Tool Usage

### User Query
```
"I want to book 3 tickets for the NBA game. My name is Sarah Johnson 
and email is sarah.j@email.com"
```

### AI Process

**Step 1**: AI identifies booking intent

**Step 2**: AI calls search tool first
```java
Tool: searchEventsByName("NBA")
Returns: Event ID 2 - NBA Finals Game 7
```

**Step 3**: AI calls booking tool
```java
Tool: bookTickets(2, "Sarah Johnson", "sarah.j@email.com", 3)
```

**Step 4**: Tool executes booking
```
Booking confirmed! Reference: BK-F7G8H9I0
Event: NBA Finals Game 7 at Staples Center
Customer: Sarah Johnson (sarah.j@email.com)
Tickets: 3
Total Amount: $750.00
Status: CONFIRMED
```

**Step 5**: AI confirms to user

```
Great! I've successfully booked 3 tickets for you.

📝 Booking Confirmation
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Reference: BK-F7G8H9I0
Event: NBA Finals Game 7
Venue: Staples Center
Date: December 8, 2025

Customer: Sarah Johnson
Email: sarah.j@email.com
Tickets: 3
Total: $750.00

Status: ✓ CONFIRMED

Please save your booking reference for future use. You can use it to 
retrieve or cancel your booking if needed.
```

---

## Example 5: Checking Availability

### User Query
```
"Do you have seats available for the Rock Concert?"
```

### AI Process

**Step 1**: AI calls search tool
```java
Tool: searchEventsByName("Rock Concert")
Returns: Event ID 1
```

**Step 2**: AI calls availability tool
```java
Tool: checkSeatAvailability(1)
```

**Step 3**: Tool returns
```
Event 'Rock Concert: The Legends' has 4998 seats available out of 5000 total seats.
```

**Step 4**: AI presents info

```
Yes! The Rock Concert: The Legends has plenty of seats available.

🎸 Rock Concert: The Legends
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Available: 4,998 out of 5,000 seats
Venue: Madison Square Garden
Date: November 23, 2025 at 7:00 PM
Price: $120 per ticket

This event has excellent availability! Would you like to book tickets?
```

---

## Example 6: Policy Question + Action

### User Query
```
"Can I cancel a booking and also show me my bookings for 
alice@example.com"
```

### AI Process

**Step 1**: RAG retrieves cancellation info
```
Retrieved: "Bookings can be cancelled using the booking reference number. 
Cancelled bookings will restore seats to the available inventory."
```

**Step 2**: AI calls tool
```java
Tool: getBookingsByEmail("alice@example.com")
```

**Step 3**: Tool returns
```
Booking Reference: BK-A1B2C3D4
Event: Rock Concert: The Legends at Madison Square Garden
Tickets: 2
Status: CONFIRMED
```

**Step 4**: AI combines information

```
Yes, you can cancel bookings! Here's how:

✓ Use your booking reference number to cancel
✓ Seats will be automatically restored to available inventory
✓ Refunds process within 5-7 business days

Your Current Bookings:
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

📌 Booking: BK-A1B2C3D4
Event: Rock Concert: The Legends
Venue: Madison Square Garden
Tickets: 2
Status: CONFIRMED

Would you like to cancel this booking? Just let me know and I can 
process it for you using the reference number.
```

---

## Example 7: Complex Multi-Tool Query

### User Query
```
"What types of events do you have, show me upcoming ones, and tell me 
about the booking process"
```

### AI Process

**Step 1**: RAG retrieves event categories
```
Retrieved: Event Categories - CONCERT, SPORTS, THEATER, CONFERENCE, FESTIVAL
```

**Step 2**: RAG retrieves booking process
```
Retrieved: To book tickets, provide event name/ID, number of tickets, 
customer name, and email address.
```

**Step 3**: AI calls tool
```java
Tool: getUpcomingEvents()
```

**Step 4**: Tool returns all upcoming events

**Step 5**: AI synthesizes comprehensive response

```
We offer 5 types of events:

🎵 CONCERTS - Musical performances (rock, classical, jazz, etc.)
🏃 SPORTS - Sporting events (basketball, soccer, etc.)
🎭 THEATER - Theatrical performances (plays, comedy, etc.)
🎤 CONFERENCES - Professional and academic events
🎊 FESTIVALS - Multi-day cultural celebrations

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Upcoming Events:

1. Comedy Night Live - November 15, 2025
2. Rock Concert: The Legends - November 23, 2025
3. Classical Symphony Night - November 28, 2025
4. FIFA World Cup Qualifier - December 3, 2025
5. NBA Finals Game 7 - December 8, 2025
(Plus 3 more events)

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

How to Book:

1. Choose your event
2. Specify number of tickets (1-10 per booking)
3. Provide your name and email
4. Confirm booking and receive reference number

Would you like to book tickets for any of these events?
```

---

## Example 8: Error Handling with Tools

### User Query
```
"Book 2 tickets for event 999"
```

### AI Process

**Step 1**: AI calls tool
```java
Tool: bookTickets(999, ...)
```

**Step 2**: Tool returns error
```
Event not found with ID: 999
```

**Step 3**: AI handles gracefully

```
I'm sorry, but I couldn't find an event with ID 999. 

Let me help you find the right event. You can:

1. Search by name: "Show me concerts"
2. Browse categories: "What sports events do you have?"
3. See all upcoming: "Show me upcoming events"

Would you like me to help you find an event?
```

---

## Example 9: Recommendation Request

### User Query
```
"I like outdoor music events and prefer prices under $100"
```

### AI Process

**Step 1**: AI calls tool
```java
Tool: getAvailableEvents()
```

**Step 2**: AI filters and analyzes

**Step 3**: AI recommends

```
Based on your preferences for outdoor music events under $100, I 
recommend:

⭐ BEST MATCH ⭐
Summer Music Festival
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Location: Central Park (Outdoor venue!)
Date: January 7, 2026
Price: $75 per ticket ✓ Under $100
Category: FESTIVAL - Music
Description: A weekend of amazing music featuring 50+ artists across 
multiple stages.

Why it's perfect for you:
✓ Outdoor setting in beautiful Central Park
✓ Multiple music genres and artists
✓ Affordable at $75 (25% under your budget)
✓ Multi-day festival experience

Available: 10,000 seats

Would you like to book tickets for this event?
```

---

## Example 10: Cancellation Flow

### User Query
```
"Cancel booking BK-A1B2C3D4"
```

### AI Process

**Step 1**: AI calls tool
```java
Tool: getBookingByReference("BK-A1B2C3D4")
```

**Step 2**: Tool confirms booking exists

**Step 3**: AI asks for confirmation

```
I found your booking:

📋 Booking Details
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Reference: BK-A1B2C3D4
Event: Rock Concert: The Legends
Date: November 23, 2025
Tickets: 2
Amount: $240.00

Are you sure you want to cancel this booking? Please confirm and I'll 
process the cancellation. Remember:
- Seats will be restored to available inventory
- Refund will process within 5-7 business days
```

**User confirms**: "Yes, cancel it"

**Step 4**: AI calls cancellation tool
```java
Tool: cancelBooking("BK-A1B2C3D4")
```

**Step 5**: AI confirms

```
✓ Booking Cancelled Successfully

Reference BK-A1B2C3D4 has been cancelled.
- 2 seats restored to available inventory
- Refund of $240.00 will be processed within 5-7 business days

If you need anything else, feel free to ask!
```

---

## Testing These Examples

You can test these examples yourself:

```bash
# Example 1: Tool usage
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Show me all concerts"}'

# Example 2: RAG usage
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is your cancellation policy?"}'

# Example 3: Combined RAG + Tools
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "How many tickets can I book at once and show me sports events?"}'

# Example 4: Multi-step booking
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Book 3 tickets for NBA game, name Sarah Johnson, email sarah.j@email.com"}'

# Example 5: Check availability
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Do you have seats for the Rock Concert?"}'
```

---

## Key Observations

### RAG Benefits Demonstrated

1. **Accurate Policies**: No hallucination about cancellation, booking limits
2. **Consistent Information**: Same policy explanation every time
3. **Source-Grounded**: Answers come from actual knowledge base

### Tools Benefits Demonstrated

1. **Real-Time Data**: Current seat availability, event listings
2. **Action Capability**: Actually books tickets, cancels bookings
3. **Data Accuracy**: Uses actual database, not AI guesses

### Combined Power

1. **Intelligence**: Knows policies (RAG) + Can act (Tools)
2. **Autonomy**: Handles complex multi-step requests
3. **User Experience**: Natural conversation → Real results

---

## Summary

These examples show how RAG and Tools transform the AI from a simple chatbot into an **intelligent agent** that:

- 📚 **Knows** company information (RAG)
- 🛠️ **Does** real work (Tools)
- 🧠 **Thinks** about combining knowledge and actions
- 💬 **Talks** naturally with users

The result is a powerful assistant that can handle real-world ticket booking scenarios end-to-end!
