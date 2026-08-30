package com.test.events.service;

import com.test.events.model.dto.EventResponseDto;
import com.test.events.model.enums.EventStatus;
import com.test.events.payload.CreateEventPayload;
import com.test.events.payload.UpdateEventPayload;

import java.time.LocalDateTime;
import java.util.List;
public interface EventService {

    EventResponseDto createEvent(CreateEventPayload payload);

    EventResponseDto getEventById(Integer id);

    EventResponseDto updateEvent(Integer id, UpdateEventPayload payload);

    void deleteEvent(Integer id);

    List<EventResponseDto> searchByCategory(String category);

    List<EventResponseDto> searchByLocation(String location);

    EventResponseDto addCapacity(Integer id, Integer additionalCapacity);

    List<EventResponseDto> searchEvents(
            EventStatus status,
            Integer eventTypeId,
            LocalDateTime from,
            LocalDateTime to);

    List<EventResponseDto> getUpcomingEvents();

    List<EventResponseDto> getDeletedEvents();

    EventResponseDto restoreEvent(Integer id);
}
