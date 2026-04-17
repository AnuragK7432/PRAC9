package com.eventhub.service;

import com.eventhub.dto.BookingRequest;
import com.eventhub.model.Booking;
import com.eventhub.model.Event;
import com.eventhub.model.User;
import com.eventhub.repository.BookingRepository;
import com.eventhub.repository.EventRepository;
import com.eventhub.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository, EventRepository eventRepository, UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    public List<Booking> findBookingsByUser(User user) {
        return bookingRepository.findByUser(user);
    }

    public List<Booking> findBookingsByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(bookingRepository::findByUser)
                .orElse(List.of());
    }

    @Transactional
    public Optional<Booking> createBooking(String username, BookingRequest request) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        Optional<Event> eventOptional = eventRepository.findById(request.getEventId());

        if (userOptional.isEmpty() || eventOptional.isEmpty()) {
            return Optional.empty();
        }

        User user = userOptional.get();
        Event event = eventOptional.get();

        if (request.getTickets() > event.getSeatsAvailable()) {
            return Optional.empty();
        }

        event.setSeatsAvailable(event.getSeatsAvailable() - request.getTickets());
        eventRepository.save(event);

        Booking booking = new Booking(user, event, request.getTickets(), LocalDateTime.now());
        return Optional.of(bookingRepository.save(booking));
    }
}
