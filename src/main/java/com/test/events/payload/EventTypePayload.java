package com.test.events.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class EventTypePayload {

    @NotBlank(message = "Event type name is required")
    @Size(max = 255, message = "Event type name must not exceed 255 characters")
    private String name;
}
