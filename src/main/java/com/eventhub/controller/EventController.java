package com.eventhub.controller;

import com.eventhub.dto.ApiResponse;
import com.eventhub.dto.BookingRequest;
import com.eventhub.dto.EventRequest;
import com.eventhub.model.Booking;
import com.eventhub.model.Event;
import com.eventhub.service.BookingService;
import com.eventhub.service.EventService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api")
public class EventController {

    private final EventService eventService;
    private final BookingService bookingService;

    public EventController(EventService eventService, BookingService bookingService) {
        this.eventService = eventService;
        this.bookingService = bookingService;
    }

    @GetMapping("/events")
    public ResponseEntity<List<Event>> getAllEvents() {
        return ResponseEntity.ok(eventService.findAll());
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<?> getEventById(@PathVariable Long id) {
        return eventService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/bookings")
    public ResponseEntity<?> createBooking(@AuthenticationPrincipal UserDetails userDetails,
                                           @Valid @RequestBody BookingRequest bookingRequest) {
        return bookingService.createBooking(userDetails.getUsername(), bookingRequest)
                .<ResponseEntity<?>>map(booking -> ResponseEntity.ok(booking))
                .orElseGet(() -> ResponseEntity.badRequest().body(new ApiResponse(false, "Booking failed. Event unavailable or insufficient seats.")));
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<Booking>> getUserBookings(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(bookingService.findBookingsByUsername(userDetails.getUsername()));
    }
}
