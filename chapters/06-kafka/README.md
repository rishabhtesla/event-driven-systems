# Chapter 06: Kafka

## Code

- `KafkaProducerConfiguration.java`
- `KafkaOrderPublisher.java`
- `KafkaKeyedDeliveryTest.java`

The embedded Kafka test is real Kafka, not a simulation. It publishes two keyed records, consumes them, and proves same partition plus increasing offsets.

Producer settings include `acks=all` and idempotence. These reduce duplicate records from producer retries but do not eliminate consumer redelivery or make downstream business state exactly once.

## Break/fix

Publish records with distinct random keys. Observe that partition selection no longer preserves one order's sequence.
