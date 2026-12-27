package com.rishabh.events.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/** Kafka adapter: the key is deliberately supplied to preserve per-key ordering. */
@Component
public class KafkaOrderPublisher {
    private final KafkaTemplate<String, String> template;

    public KafkaOrderPublisher(KafkaTemplate<String, String> template) {
        this.template = Objects.requireNonNull(template);
    }

    public CompletableFuture<Void> publish(String topic, String orderId, String payload) {
        if (topic == null || topic.isBlank() || orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("topic and orderId must not be blank");
        }
        // A producer key maps equal order IDs to one partition. Kafka guarantees
        // order only within that partition, not across the whole topic.
        return template.send(topic, orderId, payload).thenApply(ignored -> null);
    }
}
