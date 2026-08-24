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

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepo eventRepo;
    private final EventTypeRepository eventTypeRepository;
    private final EventMapper eventMapper;

    // دالة التحقق من أن تاريخ النهاية بعد تاريخ البداية
    private void validateEventDates(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        if (endDateTime.isBefore(startDateTime) || endDateTime.isEqual(startDateTime)) {
            throw new IllegalArgumentException("End date/time must be after start date/time");
        }
    }

    @Override
    public EventResponseDto createEvent(CreateEventPayload payload) {
        // التحقق من التواريخ (شرط المدرب)
        validateEventDates(payload.getStartDateTime(), payload.getEndDateTime());

        EventType eventType = eventTypeRepository.findById(payload.getEventTypeId())
                .orElseThrow(() -> new EventTypeNotFoundException("Event Type not found with id: " + payload.getEventTypeId()));

        Event event = eventMapper.toEntity(payload);
        event.setEventType(eventType);

        Event savedEvent = eventRepo.save(event);

        // استخدام startDateTime بدلاً من eventDate
        String eventCode = EventCodeUtility.generate(
                savedEvent.getCategory(),
                savedEvent.getStartDateTime(),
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
        // التحقق من التواريخ عند التحديث أيضاً
        validateEventDates(payload.getStartDateTime(), payload.getEndDateTime());

        EventType eventType = eventTypeRepository.findById(payload.getEventTypeId())
                .orElseThrow(() -> new EventTypeNotFoundException("Event Type not found with id: " + payload.getEventTypeId()));

        event.setTitle(payload.getTitle());
        event.setDescription(payload.getDescription());
        event.setLocation(payload.getLocation());
        // تحديث التواريخ الجديدة
        event.setStartDateTime(payload.getStartDateTime());
        event.setEndDateTime(payload.getEndDateTime());
        event.setCapacity(payload.getCapacity());
        event.setCategory(payload.getCategory());
        event.setEventType(eventType);

        event.setEventCode(EventCodeUtility.generate(
                payload.getCategory(),
                payload.getStartDateTime(),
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

    @Override
    public List<EventResponseDto> searchEvents(EventStatus status, Integer eventTypeId, LocalDateTime from, LocalDateTime to) {

        Specification<Event> spec = Specification.where((Specification<Event>) null);

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (eventTypeId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("eventType").get("id"), eventTypeId));
        }
        // تغيير الفلترة لتستخدم startDateTime
        if (from != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("startDateTime"), from));
        }
        if (to != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("startDateTime"), to));
        }

        List<Event> events = eventRepo.findAll(spec);
        return events.stream().map(eventMapper::toDto).toList();
    }

    @Override
    public List<EventResponseDto> getUpcomingEvents() {
        LocalDateTime now = LocalDateTime.now();

        // استخدام startDateTime لمعرفة الفعاليات القادمة
        Specification<Event> spec = Specification.<Event>where((root, query, cb) -> cb.greaterThan(root.get("startDateTime"), now))
                .and((root, query, cb) -> cb.notEqual(root.get("status"), EventStatus.CANCELLED));

        List<Event> events = eventRepo.findAll(spec);
        return events.stream().map(eventMapper::toDto).toList();
    }

    @Override
    public List<EventResponseDto> getDeletedEvents() {
        return eventRepo.findDeletedEvents()
                .stream()
                .map(eventMapper::toDto)
                .toList();
    }

    @Override
    public void restoreEvent(Integer id) {
        Event event = eventRepo.findDeletedEventById(id)
                .orElseThrow(() -> new EventNotFoundException("Deleted event not found with id: " + id));

        event.setDeletedAt(null);
        eventRepo.save(event);
    }
}