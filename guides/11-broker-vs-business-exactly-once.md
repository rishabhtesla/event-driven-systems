# Guide 11: Broker Versus Business Exactly-Once

> **Format:** written, offline-first guide. **Current code:** the repository teaches idempotency/inbox and outbox semantics with deterministic models and a real embedded Kafka ordering test. **Not implemented by this guide:** Kafka transactions, durable database inbox/outbox relay, connector, or external business side effect integration.

## Outcome

Use precise guarantees. Separate a broker record's delivery/transaction semantics from the business state that a consumer owns. Design for exactly-once **business effect** without promising a global transaction where none exists.

## 11.1 Four statements that must not be conflated

| Statement | Narrow meaning | What it does not prove |
|---|---|---|
| At-most-once delivery | A record may be lost rather than redelivered | The business action happened |
| At-least-once delivery | A record is retried/redelivered until acknowledged/progressed | The consumer action happens once |
| Idempotent producer | Selected producer retries do not append duplicate records | Consumer/database/HTTP effects are unique |
| Kafka read-process-write transaction | Kafka input offsets and Kafka output records can commit atomically in a configured scope | An arbitrary database, email, payment, or HTTP call shares the transaction |

An honest answer names the exact topics, clients, isolation modes, and external systems before saying "exactly once."

## 11.2 Outbox closes one producer-side gap

Without an outbox, a service can commit a business row then crash before publishing, or publish then roll back the business row. An outbox writes business data and a publication intent in the same local database transaction.

```text
business row + outbox(eventId, type, key, payload, status) commit together
-> relay claims/leases pending row
-> broker publish
-> mark published
```

A crash after broker publish but before `mark published` intentionally produces a retry. Therefore event ID must be stable, and consumers must deduplicate. The relay's role is reliable at-least-once publication, not final global exactly-once.

## 11.3 Inbox closes one consumer-side gap

The consumer stores a unique `(consumer identity, event ID)` claim and its domain mutation in one local transaction. If the event arrives again, the constraint indicates an already-applied effect. The offset/ack comes after commit.

```text
record(eventId)
-> INSERT inbox unique consumer/eventId + mutate domain rows in one DB transaction
-> commit DB
-> commit offset
```

An in-memory set demonstrates the idea but disappears on restart and cannot coordinate replicas. A durable inbox needs retention/archival planning, unique-index capacity, error recording, and an outcome policy for events already claimed but whose processing failed.

## 11.4 External side effects require a different boundary

If handling an event calls a payment provider or sends an email, database inbox plus Kafka offset cannot atomically prove the remote effect. Use a provider-side idempotency key derived from the business operation, record request/outcome, query/reconcile ambiguous timeouts, and make user-visible state reflect uncertainty. Do not send a second charge merely because the first response timed out.

For Kafka-only transformations, a correctly configured Kafka transaction may simplify read-process-write consistency. It still needs error/retry/rebalance design and does not remove the need to understand downstream consumers.

## 11.5 Proof plan

| Failure window | Expected behavior | Evidence |
|---|---|---|
| Service crashes before local outbox commit | No business row/event intent | Transaction test |
| Relay crashes after broker publish | Same event can be published again | Event-ID duplicate consumer test |
| Consumer crashes after DB commit | Redelivery produces no second domain mutation | Inbox + restart integration test |
| Consumer crashes after offset commit too early | Possible lost effect | Negative test demonstrating why ack order matters |
| Remote call times out after possible success | Reconciliation, not blind retry | Provider/idempotency simulation in future lab |

## Interview checkpoint

**Question:** Does Kafka exactly-once semantics make an order database update exactly once?

**Answer:** Not by itself. Kafka transactions can atomically coordinate Kafka records and consumed offsets within their configured scope, but an arbitrary order database is outside that transaction. For the business effect, I use a local database transaction with an inbox/unique event claim, commit the offset afterward, and design external calls with idempotency and reconciliation. I state this as exactly-once business effect, not global exactly-once delivery.

## Practice and review

Draw an order creation, outbox relay, inventory consumer, and payment provider. Circle every durable boundary. For each arrow, identify whether a lost acknowledgment causes loss, duplicate, or ambiguity, then name the mechanism that handles it.
