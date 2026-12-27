package com.rishabh.events.core;

import java.time.Instant;
import java.util.Objects;

/**
 * Transport-neutral event shape. eventId supports deduplication; key selects a
 * partition; type/version tell consumers how to interpret the payload.
 */
public record EventEnvelope(
        String eventId,
        String key,
        String type,
        int schemaVersion,
        String payload,
        Instant occurredAt) {
    public EventEnvelope {
        if (eventId == null || eventId.isBlank() || key == null || key.isBlank()
                || type == null || type.isBlank() || schemaVersion < 1) {
            throw new IllegalArgumentException("event identity, key, type, and schema version are required");
        }
        Objects.requireNonNull(payload);
        Objects.requireNonNull(occurredAt);
    }
}
