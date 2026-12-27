package com.rishabh.events.core;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeliverySemanticsTest {
    @Test
    void equalKeysRouteToOnePartitionAndPreserveAppendOrder() {
        PartitionedEventLog log = new PartitionedEventLog(3);
        EventEnvelope first = event("e-1", "order-7");
        EventEnvelope second = event("e-2", "order-7");

        PartitionedEventLog.EventPosition firstPosition = log.publish(first);
        PartitionedEventLog.EventPosition secondPosition = log.publish(second);

        assertEquals(firstPosition.partition(), secondPosition.partition());
        assertEquals(0L, firstPosition.offset());
        assertEquals(1L, secondPosition.offset());
        assertEquals(java.util.List.of(first, second), log.readPartition(firstPosition.partition()));
    }

    @Test
    void duplicateDeliveryHasOneBusinessEffect() {
        DeliveryEngine engine = new DeliveryEngine(new Inbox(), 3);
        AtomicInteger businessEffects = new AtomicInteger();
        EventEnvelope event = event("e-1", "order-7");

        assertEquals(DeliveryEngine.DeliveryResult.DELIVERED,
                engine.deliver(event, ignored -> businessEffects.incrementAndGet()));
        assertEquals(DeliveryEngine.DeliveryResult.DUPLICATE_IGNORED,
                engine.deliver(event, ignored -> businessEffects.incrementAndGet()));
        assertEquals(1, businessEffects.get());
    }

    @Test
    void retryableFailureEventuallyReachesDeadLetterAfterBoundedAttempts() {
        DeliveryEngine engine = new DeliveryEngine(new Inbox(), 2);

        assertEquals(DeliveryEngine.DeliveryResult.DEAD_LETTERED,
                engine.deliver(event("e-1", "order-7"), ignored -> {
                    throw new DeliveryEngine.RetryableDeliveryException("broker temporarily unavailable");
                }));

        assertEquals(1, engine.deadLetters().size());
        assertEquals(2, engine.deadLetters().get(0).attempts());
    }

    private static EventEnvelope event(String eventId, String key) {
        return new EventEnvelope(eventId, key, "OrderCreated", 1, "{}", Instant.parse("2026-01-01T00:00:00Z"));
    }
}
