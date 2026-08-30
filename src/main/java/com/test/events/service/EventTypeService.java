package com.test.events.service;

import com.test.events.model.dto.EventTypeResponseDto;
import com.test.events.payload.EventTypePayload;

import java.util.List;

public interface EventTypeService {

    EventTypeResponseDto createEventType(EventTypePayload payload);

    List<EventTypeResponseDto> getAllEventTypes();

    EventTypeResponseDto getEventTypeById(Integer id);

    EventTypeResponseDto updateEventType(Integer id, EventTypePayload payload);

    void deleteEventType(Integer id);
}
