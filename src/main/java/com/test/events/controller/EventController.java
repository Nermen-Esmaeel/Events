package com.test.events.controller;

import com.test.events.model.dto.EventResponseDto;
import com.test.events.model.enums.EventStatus;
import com.test.events.payload.CreateEventPayload;
import com.test.events.payload.UpdateEventPayload;
import com.test.events.service.EventService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/events") // ملاحظة: إذا طلب المدرب /api/events يمكنك تعديلها هنا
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

    // تم دمج دالة getEvents هنا: هذه الدالة الآن تجلب الكل أو تفلتر حسب المعطيات
    @GetMapping
    public ResponseEntity<List<EventResponseDto>> searchOrGetEvents(
            @RequestParam(required = false) EventStatus status,
            @RequestParam(required = false) Integer eventTypeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        List<EventResponseDto> events = eventService.searchEvents(status, eventTypeId, from, to);
        return ResponseEntity.ok(events);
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

    @GetMapping("/upcoming")
    public ResponseEntity<List<EventResponseDto>> getUpcomingEvents() {
        List<EventResponseDto> events = eventService.getUpcomingEvents();
        return ResponseEntity.ok(events);
    }

    // ==========================================
    // مسارات الحذف المرن (Soft Delete) الجديدة
    // ==========================================

    @GetMapping("/deleted")
    public ResponseEntity<List<EventResponseDto>> getDeletedEvents() {
        return ResponseEntity.ok(eventService.getDeletedEvents());
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<EventResponseDto> restoreEvent(@PathVariable Integer id) {
        eventService.restoreEvent(id);
        // نرجع الفعالية بعد استرجاعها ليتأكد المستخدم من نجاح العملية
        return ResponseEntity.ok(eventService.getEventById(id));
    }
}