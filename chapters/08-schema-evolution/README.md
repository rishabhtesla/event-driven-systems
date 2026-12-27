# Chapter 08: Schema Evolution

Events are contracts. A consumer can be deployed later than a producer, so additive changes are safer than rename/remove/type changes.

`EventEnvelope` has type and schemaVersion. `OrderCreatedEvent` is version one. Versioned consumers should parse known fields, ignore additive unknown fields where contract permits, and route unsupported major versions for controlled handling.

## Break/fix

Rename a required field without versioning. Explain why an old consumer can deserialize but silently misinterpret or fail the event.
