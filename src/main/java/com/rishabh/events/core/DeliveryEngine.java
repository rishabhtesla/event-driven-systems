package com.rishabh.events.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Deterministic retry/DLT model. Real brokers add durable offsets, redelivery
 * timing and consumer groups; this engine isolates the delivery semantics first.
 */
public final class DeliveryEngine {
    private final Inbox inbox;
    private final int maximumAttempts;
    private final List<DeadLetter> deadLetters = new ArrayList<>();

    public DeliveryEngine(Inbox inbox, int maximumAttempts) {
        this.inbox = Objects.requireNonNull(inbox);
        if (maximumAttempts < 1) {
            throw new IllegalArgumentException("maximumAttempts must be positive");
        }
        this.maximumAttempts = maximumAttempts;
    }

    public DeliveryResult deliver(EventEnvelope event, EventHandler handler) {
        Objects.requireNonNull(event);
        Objects.requireNonNull(handler);
        if (!inbox.claim(event.eventId())) {
            return DeliveryResult.DUPLICATE_IGNORED;
        }
        for (int attempt = 1; attempt <= maximumAttempts; attempt++) {
            try {
                handler.handle(event);
                return DeliveryResult.DELIVERED;
            } catch (RetryableDeliveryException retryable) {
                if (attempt == maximumAttempts) {
                    deadLetters.add(new DeadLetter(event, attempt, retryable.getMessage()));
                    return DeliveryResult.DEAD_LETTERED;
                }
            } catch (RuntimeException fatal) {
                deadLetters.add(new DeadLetter(event, attempt, fatal.getMessage()));
                return DeliveryResult.DEAD_LETTERED;
            }
        }
        throw new IllegalStateException("unreachable retry state");
    }

    public List<DeadLetter> deadLetters() {
        return List.copyOf(deadLetters);
    }

    @FunctionalInterface
    public interface EventHandler {
        void handle(EventEnvelope event);
    }

    public enum DeliveryResult { DELIVERED, DUPLICATE_IGNORED, DEAD_LETTERED }

    public record DeadLetter(EventEnvelope event, int attempts, String reason) { }

    public static final class RetryableDeliveryException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        public RetryableDeliveryException(String message) { super(message); }
    }
}
