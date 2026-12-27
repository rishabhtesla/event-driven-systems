package com.rishabh.events.core;

import java.util.HashSet;
import java.util.Set;

/** Consumer-local deduplication store keyed by consumed event ID. */
public final class Inbox {
    private final Set<String> processedEventIds = new HashSet<>();

    /** Returns true only for the first accepted delivery of this event ID. */
    public boolean claim(String eventId) {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("eventId must not be blank");
        }
        return processedEventIds.add(eventId);
    }

    public int size() {
        return processedEventIds.size();
    }
}
