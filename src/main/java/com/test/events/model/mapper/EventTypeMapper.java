package com.test.events.model.mapper;

import com.test.events.model.dto.EventTypeResponseDto;
import com.test.events.model.entity.EventType;
import com.test.events.payload.EventTypePayload;
import org.springframework.stereotype.Component;

@Component
public class EventTypeMapper {

    public EventType toEntity(EventTypePayload payload) {
        return EventType.builder()
                .name(payload.getName().trim())
                .build();
    }

    public void updateEntity(EventType eventType, EventTypePayload payload) {
        eventType.setName(payload.getName().trim());
    }

    public EventTypeResponseDto toResponse(EventType eventType) {
        return EventTypeResponseDto.builder()
                .id(eventType.getId())
                .name(eventType.getName())
                .build();
    }
}

