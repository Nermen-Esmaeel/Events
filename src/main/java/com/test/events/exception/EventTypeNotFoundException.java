package com.test.events.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND) // يضمن إرجاع رمز الخطأ 404 تلقائياً عند حدوثه
public class EventTypeNotFoundException extends RuntimeException {

    public EventTypeNotFoundException(String message) {
        super(message);
    }
}