package com.test.events.service.impl;

import com.test.events.exception.EventNotFoundException;
import com.test.events.exception.EventTypeNotFoundException;
import com.test.events.model.dto.EventResponseDto;
import com.test.events.model.entity.Event;
import com.test.events.model.entity.EventType;
import com.test.events.model.enums.EventStatus;
import com.test.events.model.mapper.EventMapper;
import com.test.events.payload.CreateEventPayload;
import com.test.events.payload.UpdateEventPayload;
import com.test.events.repository.EventRepo;
import com.test.events.repository.EventTypeRepository;
import com.test.events.service.EventService;
import com.test.events.util.EventCodeUtility;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventServiceImpl implements EventService {

    private final EventRepo eventRepo;
    private final EventTypeRepository eventTypeRepository;
    private final EventMapper eventMapper;

    @Override
    @Transactional
    public EventResponseDto createEvent(CreateEventPayload payload) {
        validateEventDates(payload.getStartDateTime(), payload.getEndDateTime());

        Event event = eventMapper.toEntity(payload);
        event.setEventType(getEventTypeOrThrow(payload.getEventTypeId()));

        Event savedEvent = eventRepo.save(event);
        savedEvent.setEventCode(generateEventCode(savedEvent));

        return eventMapper.toDto(eventRepo.save(savedEvent));
    }

    @Override
    public EventResponseDto getEventById(Integer id) {
        return eventMapper.toDto(getEventOrThrow(id));
    }

    @Override
    @Transactional
    public EventResponseDto updateEvent(Integer id, UpdateEventPayload payload) {
        Event event = getEventOrThrow(id);
        applyUpdates(event, payload);

        return eventMapper.toDto(eventRepo.save(event));
    }

    private void applyUpdates(Event event, UpdateEventPayload payload) {
        validateEventDates(payload.getStartDateTime(), payload.getEndDateTime());

        event.setTitle(payload.getTitle());
        event.setDescription(payload.getDescription());
        event.setLocation(payload.getLocation());
        event.setStartDateTime(payload.getStartDateTime());
        event.setEndDateTime(payload.getEndDateTime());
        event.setCapacity(payload.getCapacity());
        event.setCategory(payload.getCategory());
        event.setStatus(payload.getStatus());
        event.setEventType(getEventTypeOrThrow(payload.getEventTypeId()));
        event.setEventCode(generateEventCode(event));
    }

    @Override
    @Transactional
    public void deleteEvent(Integer id) {
        eventRepo.delete(getEventOrThrow(id));
    }

    @Override
    public List<EventResponseDto> searchByCategory(String category) {
        List<Event> events = eventRepo.findByCategoryIgnoreCase(category);
        return toResponseList(events);
    }

    @Override
    public List<EventResponseDto> searchByLocation(String location) {
        List<Event> events = eventRepo.findByLocationContainingIgnoreCase(location);
        return toResponseList(events);
    }

    @Override
    @Transactional
    public EventResponseDto addCapacity(Integer id, Integer additionalCapacity) {
        validateAdditionalCapacity(additionalCapacity);

        Event event = getEventOrThrow(id);
        event.setCapacity(event.getCapacity() + additionalCapacity);

        return eventMapper.toDto(eventRepo.save(event));
    }

    @Override
    public List<EventResponseDto> searchEvents(
            EventStatus status,
            Integer eventTypeId,
            LocalDateTime from,
            LocalDateTime to) {
        validateDateRange(from, to);

        Specification<Event> specification = buildEventSpecification(
                status, eventTypeId, from, to);

        return toResponseList(eventRepo.findAll(specification));
    }

    @Override
    public List<EventResponseDto> getUpcomingEvents() {
        LocalDateTime now = LocalDateTime.now();

        Specification<Event> specification = (root, query, criteriaBuilder) ->
                criteriaBuilder.and(
                        criteriaBuilder.greaterThan(
                                root.get("startDateTime"), now),
                        criteriaBuilder.notEqual(
                                root.get("status"), EventStatus.CANCELLED));

        return toResponseList(eventRepo.findAll(specification));
    }

    @Override
    public List<EventResponseDto> getDeletedEvents() {
        return toResponseList(eventRepo.findDeletedEvents());
    }

    @Override
    @Transactional
    public EventResponseDto restoreEvent(Integer id) {
        Event event = eventRepo.findDeletedEventById(id)
                .orElseThrow(() -> new EventNotFoundException(
                        "Deleted event not found with id: " + id));

        event.setDeletedAt(null);
        Event restoredEvent = eventRepo.save(event);

        return eventMapper.toDto(restoredEvent);
    }

    private Event getEventOrThrow(Integer id) {
        return eventRepo.findById(id)
                .orElseThrow(() -> new EventNotFoundException(
                        "Event not found with id: " + id));
    }

    private EventType getEventTypeOrThrow(Integer eventTypeId) {
        return eventTypeRepository.findById(eventTypeId)
                .orElseThrow(() -> new EventTypeNotFoundException(
                        "Event Type not found with id: " + eventTypeId));
    }

    private String generateEventCode(Event event) {
        return EventCodeUtility.generate(
                event.getCategory(),
                event.getStartDateTime(),
                event.getId());
    }

    private void validateEventDates(
            LocalDateTime startDateTime,
            LocalDateTime endDateTime) {
        if (startDateTime == null
                || endDateTime == null
                || !endDateTime.isAfter(startDateTime)) {
            throw new IllegalArgumentException(
                    "End date/time must be after start date/time");
        }
    }

    private void validateDateRange(LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null && to.isBefore(from)) {
            throw new IllegalArgumentException(
                    "The 'to' date must be after or equal to the 'from' date");
        }
    }

    private void validateAdditionalCapacity(Integer additionalCapacity) {
        if (additionalCapacity == null || additionalCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Additional capacity must be greater than zero");
        }
    }

    private Specification<Event> buildEventSpecification(
            EventStatus status,
            Integer eventTypeId,
            LocalDateTime from,
            LocalDateTime to) {
        Specification<Event> specification = (root, query, criteriaBuilder) ->
                criteriaBuilder.conjunction();

        if (status != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("status"), status));
        }
        if (eventTypeId != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(
                            root.get("eventType").get("id"), eventTypeId));
        }
        if (from != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.greaterThanOrEqualTo(
                            root.get("startDateTime"), from));
        }
        if (to != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.lessThanOrEqualTo(
                            root.get("startDateTime"), to));
        }

        return specification;
    }

    private List<EventResponseDto> toResponseList(List<Event> events) {
        return events.stream()
                .map(eventMapper::toDto)
                .toList();
    }
}
