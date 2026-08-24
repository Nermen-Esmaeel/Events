package com.test.events.controller;

import com.test.events.exception.EventTypeNotFoundException;
import com.test.events.model.entity.EventType;
import com.test.events.repository.EventTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/event-types")
@RequiredArgsConstructor
public class EventTypeController {

    private final EventTypeRepository eventTypeRepository;

    // 1. إنشاء نوع فعالية جديد (مع التحقق من عدم التكرار)
    @PostMapping
    public ResponseEntity<EventType> createEventType(@RequestBody EventType eventType) {
        if (eventTypeRepository.existsByName(eventType.getName())) {
            throw new IllegalArgumentException("Event Type name already exists: " + eventType.getName());
        }
        EventType savedType = eventTypeRepository.save(eventType);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedType);
    }

    // 2. جلب جميع أنواع الفعاليات
    @GetMapping
    public ResponseEntity<List<EventType>> getAllEventTypes() {
        List<EventType> types = eventTypeRepository.findAll();
        return ResponseEntity.ok(types);
    }

    // 3. جلب نوع فعالية برقم المعرف
    @GetMapping("/{id}")
    public ResponseEntity<EventType> getEventTypeById(@PathVariable Integer id) {
        EventType eventType = eventTypeRepository.findById(id)
                .orElseThrow(() -> new EventTypeNotFoundException("Event Type not found with id: " + id));
        return ResponseEntity.ok(eventType);
    }

    // 4. تعديل نوع فعالية
    @PutMapping("/{id}")
    public ResponseEntity<EventType> updateEventType(@PathVariable Integer id, @RequestBody EventType updatedDetails) {
        EventType eventType = eventTypeRepository.findById(id)
                .orElseThrow(() -> new EventTypeNotFoundException("Event Type not found with id: " + id));

        // التحقق من أن الاسم الجديد غير مستخدم من قبل نوع آخر
        if (eventTypeRepository.existsByName(updatedDetails.getName()) &&
                !eventType.getName().equals(updatedDetails.getName())) {
            throw new IllegalArgumentException("Event Type name already exists: " + updatedDetails.getName());
        }

        eventType.setName(updatedDetails.getName());
        EventType savedType = eventTypeRepository.save(eventType);
        return ResponseEntity.ok(savedType);
    }

    // 5. حذف نوع فعالية
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEventType(@PathVariable Integer id) {
        EventType eventType = eventTypeRepository.findById(id)
                .orElseThrow(() -> new EventTypeNotFoundException("Event Type not found with id: " + id));

        eventTypeRepository.delete(eventType);
        return ResponseEntity.noContent().build();
    }
}