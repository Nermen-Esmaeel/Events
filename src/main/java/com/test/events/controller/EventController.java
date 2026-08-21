package com.test.events.controller;


import com.test.events.model.dto.EventResponseDto;
import com.test.events.payload.CreateEventPayload;
import com.test.events.payload.UpdateEventPayload;
import com.test.events.service.EventService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/events" )
@RequiredArgsConstructor
@Validated
public class EventController {

    private final EventService eventService;

    @PostMapping
    public ResponseEntity<EventResponseDto> createEvent(
            @Valid @RequestBody CreateEventPayload payload) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventService.createEvent(payload));
    }

    @GetMapping
    public ResponseEntity<List<EventResponseDto>> getEvents() {
        return ResponseEntity.ok(eventService.getEvents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDto> getEventById(@PathVariable Integer id) {
        return ResponseEntity.ok(eventService.getEventById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponseDto> updateEvent(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateEventPayload payload) {

        return ResponseEntity.ok(eventService.updateEvent(id, payload));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Integer id) {
        eventService.deleteEvent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<EventResponseDto>> searchByCategory(
            @PathVariable String category) {

        return ResponseEntity.ok(eventService.searchByCategory(category));
    }

    @GetMapping("/location")
    public ResponseEntity<List<EventResponseDto>> searchByLocation(
            @RequestParam String location) {

        return ResponseEntity.ok(eventService.searchByLocation(location));
    }

    @PostMapping("/{id}/capacity")
    public ResponseEntity<EventResponseDto> addCapacity(
            @PathVariable Integer id,
            @RequestParam @Positive Integer additionalCapacity) {

        return ResponseEntity.ok(eventService.addCapacity(id, additionalCapacity));
    }
}