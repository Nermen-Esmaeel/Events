package com.test.events.service.impl;

import com.test.events.exception.EventAlreadyExistsException;
import com.test.events.exception.EventTypeNotFoundException;
import com.test.events.model.dto.EventTypeResponseDto;
import com.test.events.model.entity.EventType;
import com.test.events.model.mapper.EventTypeMapper;
import com.test.events.payload.EventTypePayload;
import com.test.events.repository.EventTypeRepository;
import com.test.events.service.EventTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventTypeServiceImpl implements EventTypeService {

    private final EventTypeRepository eventTypeRepository;
    private final EventTypeMapper eventTypeMapper;

    @Override
    @Transactional
    public EventTypeResponseDto createEventType(EventTypePayload payload) {
        String name = normalizeName(payload.getName());
        validateNameIsAvailable(name);

        EventType eventType = eventTypeMapper.toEntity(payload);
        return eventTypeMapper.toResponse(eventTypeRepository.save(eventType));
    }

    @Override
    public List<EventTypeResponseDto> getAllEventTypes() {
        return eventTypeRepository.findAll().stream()
                .map(eventTypeMapper::toResponse)
                .toList();
    }

    @Override
    public EventTypeResponseDto getEventTypeById(Integer id) {
        return eventTypeMapper.toResponse(getEventTypeOrThrow(id));
    }

    @Override
    @Transactional
    public EventTypeResponseDto updateEventType(
            Integer id,
            EventTypePayload payload) {
        EventType eventType = getEventTypeOrThrow(id);
        String newName = normalizeName(payload.getName());

        if (!eventType.getName().equals(newName)) {
            validateNameIsAvailable(newName);
        }

        eventType.setName(newName);
        return eventTypeMapper.toResponse(eventTypeRepository.save(eventType));
    }

    @Override
    @Transactional
    public void deleteEventType(Integer id) {
        eventTypeRepository.delete(getEventTypeOrThrow(id));
    }

    private EventType getEventTypeOrThrow(Integer id) {
        return eventTypeRepository.findById(id)
                .orElseThrow(() -> new EventTypeNotFoundException(
                        "Event Type not found with id: " + id));
    }

    private void validateNameIsAvailable(String name) {
        if (eventTypeRepository.existsByName(name)) {
            throw new EventAlreadyExistsException(
                    "Event Type name already exists: " + name);
        }
    }

    private String normalizeName(String name) {
        return name.trim();
    }
}
