# Guide 16: Senior Event-System Scenarios

> **Format:** offline-first capstone. The scenarios reference design targets and future labs. Distinguish the repository's deterministic models and embedded Kafka ordering test from production integrations in every answer.

## How to practice

Use two minutes for assumptions, five minutes for an event/transaction diagram, five minutes for failure/tests/signals, and three minutes for trade-offs. A strong answer names the business effect, event ID, key/order, durable boundary, acknowledgment, retry terminal path, and operating owner.

## Scenario 1: Double shipment after restart

**Prompt:** A shipment consumer updates the database, crashes, and restarts before committing its Kafka offset.

**Strong answer outline:** Keep a durable inbox/event-ID unique claim and shipment mutation in one local transaction. Commit the offset after commit. On redelivery, detect the existing effect and acknowledge safely. Test the crash window; monitor inbox duplicates. Do not say an offset commit is a business transaction.

## Scenario 2: Payment call times out

**Prompt:** An order event triggers a payment provider. The HTTP request times out after the provider may have charged the customer.

**Strong answer outline:** Derive a stable provider idempotency key from the business operation, persist request/outcome state, query/reconcile the provider, and expose an ambiguous/reconciliation state. Do not retry a second charge just because the response timed out. Kafka transactions do not atomically include the provider.

## Scenario 3: Hot customer key

**Prompt:** One customer produces 70% of events and its partition's lag grows.

**Strong answer outline:** Explain per-key order/partition serialization and why more consumers do not split that key. Measure service time, batch/poll behavior, downstream saturation, and whether the business invariant actually needs all events on one key. Consider key refinement only if ordering semantics allow it; otherwise plan capacity/processing improvements around the serial stream.

## Scenario 4: Add a new event field

**Prompt:** `OrderCreated` must include currency, while analytics and inventory consumers are deployed independently.

**Strong answer outline:** Classify whether missing currency has a safe default. Write old/new fixtures and compatibility matrix. Use additive optional field plus tolerant consumers if safe, or new version/type/dual-publish if semantic change. Deploy in a compatible order, monitor version/decode errors, update DLT/replay handling, and keep retained history readable.

## Scenario 5: Poison event blocks order flow

**Prompt:** A malformed event is at the head of a partition and later records for the same key wait.

**Strong answer outline:** Validate/classify it as non-retryable, preserve metadata in DLT, choose a documented ordering policy, alert owner, fix root cause, then replay in a controlled/audited/idempotent way. Explain the trade-off between strict per-key order and moving later events forward.

## Scenario 6: Outbox relay duplicate

**Prompt:** Relay publishes `OrderCreated`, crashes before marking its outbox row published, and sends it again on restart.

**Strong answer outline:** Treat duplicate publication as expected at-least-once behavior. Preserve stable event ID/key, claim it in consumer inbox, make the consumer business effect idempotent, and test the relay window. Do not delete the outbox row before a safe state transition or claim relay-level exactly-once.

## Scenario 7: Broker comparison under deadline

**Prompt:** Select Kafka, RabbitMQ, SQS, or CDC for notification, work queue, audit replay, and database-change publication.

**Strong answer outline:** Tie each choice to routing/replay/order/operational ownership, then state retry/DLT/idempotency/security. Use outbox plus CDC only when explicit business intent and reliable capture fit. Avoid generic claims that all queues/logs have the same ack or replay semantics.

## Scenario 8: Unauthorized replay request

**Prompt:** An operator asks to replay an entire DLT to fix an incident.

**Strong answer outline:** Verify incident scope, schema compatibility, sensitive-data policy, business idempotency, target consumer readiness, bounded selection/rate, approval/audit, and metrics. Prefer a staged replay path. Preserve source evidence. Reject an uncontrolled replay that could charge, email, or mutate historical state again.

## Final interview checkpoint

**Question:** What does exactly-once mean in your event system?

**Answer:** I state the scope. Kafka can provide idempotent producer behavior and, for correctly configured Kafka read-process-write paths, transactional guarantees for records and offsets. Business state across databases and external services still needs idempotency, outbox/inbox, provider keys, and reconciliation. My usual goal is at-least-once delivery with exactly-once business effect, demonstrated with durable boundaries, failure tests, and replay/operations controls.

## Scorecard

Score 0–2 for **business invariant**, **event identity/key**, **durable steps**, **failure/retry**, **schema/security**, and **operations/test evidence**. Rework any answer that calls the in-memory model a broker or calls embedded Kafka ordering a full production Kafka implementation.
