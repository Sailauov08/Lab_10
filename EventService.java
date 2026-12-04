package com.example.events;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class EventService {
    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    public List<Event> getEvents() {
        return repository.findAll(Sort.by("id"));
    }

    public Event getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    public Event addEvent(EventRequest request) {
        validate(request);
        return repository.save(new Event(request.title().trim(), request.location().trim()));
    }

    public Event updateEvent(Long id, EventRequest request) {
        validate(request);
        Event event = getById(id);
        event.setTitle(request.title().trim());
        event.setLocation(request.location().trim());
        return repository.save(event);
    }

    public void deleteEvent(Long id) {
        repository.delete(getById(id));
    }

    private void validate(EventRequest request) {
        if (request == null || request.title() == null || request.location() == null
                || request.title().isBlank() || request.location().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title and location are required");
        }
        if (request.title().trim().length() > 255 || request.location().trim().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Maximum length is 255 characters");
        }
    }
}
