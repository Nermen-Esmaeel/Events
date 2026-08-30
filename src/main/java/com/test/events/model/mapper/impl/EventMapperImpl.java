package com.test.events.model.mapper.impl;

import com.test.events.model.dto.EventResponseDto;
import com.test.events.model.entity.Event;
import com.test.events.model.mapper.EventMapper;
import com.test.events.payload.CreateEventPayload;
import org.springframework.stereotype.Component;

@Component
public class EventMapperImpl implements EventMapper {

    @Override
    public Event toEntity(CreateEventPayload payload) {
        return Event.builder()
                .title(payload.getTitle())
                .description(payload.getDescription())
                .location(payload.getLocation())
                .startDateTime(payload.getStartDateTime())
                .endDateTime(payload.getEndDateTime())
                .capacity(payload.getCapacity())
                .category(payload.getCategory())
                .status(payload.getStatus())
                .build();
    }

    @Override
    public EventResponseDto toDto(Event event) {
        return EventResponseDto.builder()
                .id(event.getId())
                .eventCode(event.getEventCode())
                .title(event.getTitle())
                .description(event.getDescription())
                .location(event.getLocation())
                .startDateTime(event.getStartDateTime())
                .endDateTime(event.getEndDateTime())
                .capacity(event.getCapacity())
                .category(event.getCategory())
                .status(event.getStatus())
                .eventTypeId(event.getEventType() == null ? null : event.getEventType().getId())
                .eventTypeName(event.getEventType() == null ? null : event.getEventType().getName())
                .build();
    }
}
