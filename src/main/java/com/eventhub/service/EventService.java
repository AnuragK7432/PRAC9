package com.eventhub.service;

import com.eventhub.dto.EventRequest;
import com.eventhub.model.Event;
import com.eventhub.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    public Optional<Event> findById(Long id) {
        return eventRepository.findById(id);
    }

    @Transactional
    public Event createEvent(EventRequest request) {
        Event event = new Event(request.getTitle(), request.getDescription(), request.getEventDate(), request.getCapacity());
        return eventRepository.save(event);
    }

    @Transactional
    public Optional<Event> updateEvent(Long id, EventRequest request) {
        return eventRepository.findById(id).map(event -> {
            event.setTitle(request.getTitle());
            event.setDescription(request.getDescription());
            event.setEventDate(request.getEventDate());
            event.setCapacity(request.getCapacity());
            if (event.getSeatsAvailable() > request.getCapacity()) {
                event.setSeatsAvailable(request.getCapacity());
            }
            return eventRepository.save(event);
        });
    }

    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }
}
