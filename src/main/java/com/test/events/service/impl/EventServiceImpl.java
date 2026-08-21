package com.test.events.service.impl;

import com.test.events.exception.EventNotFoundException;
import com.test.events.model.dto.EventResponseDto;
import com.test.events.model.entity.Event;
import com.test.events.model.mapper.EventMapper;
import com.test.events.payload.CreateEventPayload;
import com.test.events.payload.UpdateEventPayload;
import com.test.events.repository.EventRepo;
import com.test.events.service.EventService;
import com.test.events.util.EventCodeUtility;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepo eventRepo;
    private final EventMapper eventMapper;

    @Override
    public EventResponseDto createEvent(CreateEventPayload payload) {
        Event event = eventMapper.toEntity(payload);

        // الحفظ الأول يُنشئ eventId تلقائيًا.
        Event savedEvent = eventRepo.save(event);

        String eventCode = EventCodeUtility.generate(
                savedEvent.getCategory(),
                savedEvent.getEventDate(),
                savedEvent.getId()
        );

        savedEvent.setEventCode(eventCode);
        Event updatedEvent = eventRepo.save(savedEvent);

        return eventMapper.toDto(updatedEvent);
    }

    @Override
    public List<EventResponseDto> getEvents() {
        return eventRepo.findAll()
                .stream()
                .map(eventMapper::toDto)
                .toList();
    }

    @Override
    public EventResponseDto getEventById(Integer id) {
        return eventMapper.toDto(findEventById(id));
    }

    @Override
    public EventResponseDto updateEvent(Integer id, UpdateEventPayload payload) {
        Event event = findEventById(id);
        applyUpdates(event, payload);

        return eventMapper.toDto(eventRepo.save(event));
    }

    private void applyUpdates(Event event, UpdateEventPayload payload) {
        event.setTitle(payload.getTitle());
        event.setDescription(payload.getDescription());
        event.setLocation(payload.getLocation());
        event.setEventDate(payload.getEventDate());
        event.setCapacity(payload.getCapacity());
        event.setCategory(payload.getCategory());

        event.setEventCode(EventCodeUtility.generate(
                payload.getCategory(),
                payload.getEventDate(),
                event.getId()
        ));
    }

    @Override
    public void deleteEvent(Integer id) {
        Event event = findEventById(id);
        eventRepo.delete(event);
    }

    @Override
    public List<EventResponseDto> searchByCategory(String category) {
        List<Event> events = eventRepo.findByCategoryIgnoreCase(category);

        if (events.isEmpty()) {
            throw new EventNotFoundException(
                    "No events found for category: " + category
            );
        }

        return events.stream()
                .map(eventMapper::toDto)
                .toList();
    }

    @Override
    public List<EventResponseDto> searchByLocation(String location) {
        List<Event> events = eventRepo.findByLocationContainingIgnoreCase(location);

        if (events.isEmpty()) {
            throw new EventNotFoundException(
                    "No events found for location: " + location
            );
        }

        return events.stream()
                .map(eventMapper::toDto)
                .toList();
    }

    @Override
    public EventResponseDto addCapacity(Integer id, Integer additionalCapacity) {
        if (additionalCapacity == null || additionalCapacity <= 0) {
            throw new IllegalArgumentException("Additional capacity must be greater than zero");
        }

        Event event = findEventById(id);
        event.setCapacity(event.getCapacity() + additionalCapacity);

        Event updatedEvent = eventRepo.save(event);
        return eventMapper.toDto(updatedEvent);
    }

    private Event findEventById(Integer id) {
        return eventRepo.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event not found"));
    }
}