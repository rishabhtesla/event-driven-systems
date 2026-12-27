# Chapter 01: Delivery Semantics

## Code

- `core/EventEnvelope.java`
- `core/DeliveryEngine.java`
- `core/DeliverySemanticsTest.java`

At-most-once can lose work. At-least-once can redeliver. Exactly-once business effect requires idempotency at the consumer-side state change.

The delivery engine models retry and DLT deterministically. It is not a broker; it isolates the failure logic before Kafka infrastructure obscures it.

## Break/fix

Acknowledge before applying business effect. Simulate a crash after acknowledgment and explain message loss.
