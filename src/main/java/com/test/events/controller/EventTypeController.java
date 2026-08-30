package com.test.events.controller;

import com.test.events.model.dto.EventTypeResponseDto;
import com.test.events.payload.EventTypePayload;
import com.test.events.service.EventTypeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/event-types")
@RequiredArgsConstructor
@Validated
public class EventTypeController {

    private final EventTypeService eventTypeService;

    @PostMapping
    public ResponseEntity<EventTypeResponseDto> createEventType(
            @Valid @RequestBody EventTypePayload payload) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventTypeService.createEventType(payload));
    }

    @GetMapping
    public ResponseEntity<List<EventTypeResponseDto>> getAllEventTypes() {
        return ResponseEntity.ok(eventTypeService.getAllEventTypes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventTypeResponseDto> getEventTypeById(
            @PathVariable @Positive Integer id) {
        return ResponseEntity.ok(eventTypeService.getEventTypeById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventTypeResponseDto> updateEventType(
            @PathVariable @Positive Integer id,
            @Valid @RequestBody EventTypePayload payload) {
        return ResponseEntity.ok(
                eventTypeService.updateEventType(id, payload));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEventType(
            @PathVariable @Positive Integer id) {
        eventTypeService.deleteEventType(id);
        return ResponseEntity.noContent().build();
    }
}
