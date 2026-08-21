package com.test.events.util;

import java.time.LocalDateTime;
import java.util.Locale;

public final class EventCodeUtility {

    private EventCodeUtility() {
    }

    public static String generate(
            String category,
            LocalDateTime eventDate,
            Integer eventId) {

        String categoryCode = getCategoryCode(category);
        int year = eventDate.getYear();

        return String.format(
                "EVT-%s-%d-%04d",
                categoryCode,
                year,
                eventId
        );
    }

    private static String getCategoryCode(String category) {
        String normalizedCategory = category == null
                ? ""
                : category.replaceAll("[^\\p{L}\\p{N}]", "")
                .toUpperCase(Locale.ROOT);

        if (normalizedCategory.isEmpty()) {
            return "GEN";
        }

        if (normalizedCategory.length() >= 3) {
            return normalizedCategory.substring(0, 3);
        }

        return (normalizedCategory + "XXX").substring(0, 3);
    }
}