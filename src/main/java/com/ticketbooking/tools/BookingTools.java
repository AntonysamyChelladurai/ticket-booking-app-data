package com.ticketbooking.tools;

import com.ticketbooking.dto.BookingRequest;
import com.ticketbooking.dto.BookingResponse;
import com.ticketbooking.entity.Booking;
import com.ticketbooking.entity.Event;
import com.ticketbooking.service.BookingService;
import com.ticketbooking.service.EventService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Tools that the AI assistant can use to interact with the booking system.
 * These are automatically discovered and used by Langchain4j.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class BookingTools {
    
    private final EventService eventService;
    private final BookingService bookingService;
    
    @Tool("Search for events by name. Returns a list of events matching the search term.")
    public String searchEventsByName(String searchTerm) {
        log.info("Tool called: searchEventsByName with term: {}", searchTerm);
        List<Event> events = eventService.searchEventsByName(searchTerm);
        return formatEventsResponse(events);
    }
    
    @Tool("Get all events in a specific category (CONCERT, SPORTS, THEATER, CONFERENCE, FESTIVAL)")
    public String getEventsByCategory(String category) {
        log.info("Tool called: getEventsByCategory with category: {}", category);
        List<Event> events = eventService.getEventsByCategory(category);
        return formatEventsResponse(events);
    }
    
    @Tool("Get all upcoming events in the next 3 months")
    public String getUpcomingEvents() {
        log.info("Tool called: getUpcomingEvents");
        List<Event> events = eventService.getUpcomingEvents();
        return formatEventsResponse(events);
    }
    
    @Tool("Get all events with available seats")
    public String getAvailableEvents() {
        log.info("Tool called: getAvailableEvents");
        List<Event> events = eventService.getAvailableEvents();
        return formatEventsResponse(events);
    }
    
    @Tool("Get detailed information about a specific event by ID")
    public String getEventDetails(Long eventId) {
        log.info("Tool called: getEventDetails with ID: {}", eventId);
        try {
            Event event = eventService.getEventById(eventId);
            return formatSingleEvent(event);
        } catch (Exception e) {
            return "Event not found with ID: " + eventId;
        }
    }
    
    @Tool("Check seat availability for a specific event")
    public String checkSeatAvailability(Long eventId) {
        log.info("Tool called: checkSeatAvailability for event: {}", eventId);
        try {
            Event event = eventService.getEventById(eventId);
            return String.format("Event '%s' has %d seats available out of %d total seats.",
                    event.getName(), event.getAvailableSeats(), event.getTotalSeats());
        } catch (Exception e) {
            return "Event not found with ID: " + eventId;
        }
    }
    
    @Tool("Book tickets for an event. Requires eventId, customerName, customerEmail, and numberOfTickets")
    public String bookTickets(Long eventId, String customerName, String customerEmail, int numberOfTickets) {
        log.info("Tool called: bookTickets for event: {} by {}", eventId, customerName);
        try {
            BookingRequest request = new BookingRequest();
            request.setEventId(eventId);
            request.setCustomerName(customerName);
            request.setCustomerEmail(customerEmail);
            request.setNumberOfTickets(numberOfTickets);
            
            BookingResponse response = bookingService.createBooking(request);
            
            return String.format(
                    "Booking confirmed! Reference: %s\n" +
                    "Event: %s at %s\n" +
                    "Customer: %s (%s)\n" +
                    "Tickets: %d\n" +
                    "Total Amount: $%.2f\n" +
                    "Status: %s",
                    response.getBookingReference(),
                    response.getEventName(),
                    response.getVenue(),
                    response.getCustomerName(),
                    response.getCustomerEmail(),
                    response.getNumberOfTickets(),
                    response.getTotalAmount(),
                    response.getStatus()
            );
        } catch (Exception e) {
            return "Booking failed: " + e.getMessage();
        }
    }
    
    @Tool("Get booking details by booking reference number")
    public String getBookingByReference(String bookingReference) {
        log.info("Tool called: getBookingByReference with ref: {}", bookingReference);
        try {
            BookingResponse booking = bookingService.getBookingByReference(bookingReference);
            return formatBookingResponse(booking);
        } catch (Exception e) {
            return "Booking not found with reference: " + bookingReference;
        }
    }
    
    @Tool("Get all bookings for a customer email address")
    public String getBookingsByEmail(String email) {
        log.info("Tool called: getBookingsByEmail for: {}", email);
        List<BookingResponse> bookings = bookingService.getBookingsByEmail(email);
        if (bookings.isEmpty()) {
            return "No bookings found for email: " + email;
        }
        return bookings.stream()
                .map(this::formatBookingResponse)
                .collect(Collectors.joining("\n\n"));
    }
    
    @Tool("Cancel a booking by booking reference number")
    public String cancelBooking(String bookingReference) {
        log.info("Tool called: cancelBooking for ref: {}", bookingReference);
        try {
            BookingResponse booking = bookingService.cancelBooking(bookingReference);
            return String.format("Booking %s has been cancelled successfully. %d seats have been restored.",
                    bookingReference, booking.getNumberOfTickets());
        } catch (Exception e) {
            return "Cancellation failed: " + e.getMessage();
        }
    }
    
    @Tool("Search events by venue name")
    public String searchEventsByVenue(String venue) {
        log.info("Tool called: searchEventsByVenue with venue: {}", venue);
        List<Event> events = eventService.searchEventsByVenue(venue);
        return formatEventsResponse(events);
    }
    
    private String formatEventsResponse(List<Event> events) {
        if (events.isEmpty()) {
            return "No events found.";
        }
        
        return events.stream()
                .map(this::formatSingleEvent)
                .collect(Collectors.joining("\n\n"));
    }
    
    private String formatSingleEvent(Event event) {
        return String.format(
                "ID: %d | %s\n" +
                "Venue: %s\n" +
                "Date: %s\n" +
                "Category: %s\n" +
                "Price: $%.2f per ticket\n" +
                "Available Seats: %d / %d\n" +
                "Description: %s",
                event.getId(),
                event.getName(),
                event.getVenue(),
                event.getEventDate(),
                event.getCategory(),
                event.getTicketPrice(),
                event.getAvailableSeats(),
                event.getTotalSeats(),
                event.getDescription()
        );
    }
    
    private String formatBookingResponse(BookingResponse booking) {
        return String.format(
                "Booking Reference: %s\n" +
                "Event: %s at %s\n" +
                "Event Date: %s\n" +
                "Customer: %s (%s)\n" +
                "Tickets: %d\n" +
                "Total: $%.2f\n" +
                "Status: %s\n" +
                "Booked on: %s",
                booking.getBookingReference(),
                booking.getEventName(),
                booking.getVenue(),
                booking.getEventDate(),
                booking.getCustomerName(),
                booking.getCustomerEmail(),
                booking.getNumberOfTickets(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getBookingDate()
        );
    }
}
