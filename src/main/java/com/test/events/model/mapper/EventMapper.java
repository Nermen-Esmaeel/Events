package com.test.events.model.mapper;

import com.test.events.model.dto.EventResponseDto;
import com.test.events.model.entity.Event;
import com.test.events.payload.CreateEventPayload;

public interface EventMapper {

    Event toEntity(CreateEventPayload payload);

    EventResponseDto toDto(Event event);
}
