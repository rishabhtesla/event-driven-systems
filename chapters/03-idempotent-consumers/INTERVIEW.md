# Interview Revision

**30 seconds:** Consumers must assume duplicates. I use an inbox/idempotency record keyed by consumer and event ID in the same local transaction as the business effect.
