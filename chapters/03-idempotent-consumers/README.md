# Chapter 03: Idempotent Consumers

## Code

- `core/Inbox.java`
- `core/DeliveryEngine.java`
- duplicate-delivery test

The inbox claims event ID before repeating a business effect. In production this is usually a database table with a unique `(consumer, event_id)` constraint in the same transaction as the consumer's state change.

Do not use in-memory Set as production deduplication. It disappears on restart and does not coordinate replicas. It exists here to expose semantics clearly.

## Break/fix

Remove inbox claim and deliver the same EventEnvelope twice. Observe two business effect attempts.
