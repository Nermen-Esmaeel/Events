package com.test.events.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class EventTypeResponseDto {

    private final Integer id;
    private final String name;
}
