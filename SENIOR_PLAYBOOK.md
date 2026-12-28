# Senior Event-Driven Systems Interview Playbook

> **Use with:** [the senior map](SENIOR_CURRICULUM.md) and [progress checklist](PROGRESS.md). These prompts are offline-first. They do not turn the in-memory teaching model or embedded Kafka test into a production integration claim.

## Answer structure for every event question

1. **Name the business effect and owner.** What state changes, in which database/service, and what makes it idempotent?
2. **Name the message identity and order key.** An event ID and aggregate key solve different problems.
3. **Draw durable steps and acknowledgments.** Include database commit, broker append, consumer effect, and offset/ack.
4. **Classify failures.** Retry transient failures; quarantine poison/unsupported events; reconcile ambiguous effects.
5. **State proof and operations.** Give test windows, schema compatibility checks, lag/DLT metrics, and a replay procedure.
6. **State trade-offs.** Ordering limits parallelism; retention costs storage; more retries can amplify an outage.

## Short-answer cards

### Producer and partitions

A Kafka producer chooses a partition from the record key. Equal keys preserve append order within one partition; different keys have no global order. `acks=all` and idempotent producer settings reduce a producer-retry duplicate class, but a broker acknowledgment lost to a client still creates an ambiguous caller outcome and consumer duplication remains possible.

### Consumer groups and offsets

A consumer group shares partitions: one active group member owns a partition at a time. An offset is progress for a group/partition, not proof that downstream business work completed. Commit/ack only after the durable local effect and inbox claim are committed. During rebalance, stop using revoked partitions, finish or abort bounded in-flight work according to the client contract, and expect redelivery around the handoff.

### Exactly-once language

Kafka transactions can provide a narrow read-process-write guarantee for Kafka records when correctly configured and read with isolation. They do not atomically commit an arbitrary external database, email, HTTP call, or payment. For business effects, use idempotency/inbox records and reconciliation. Say the exact scope of any "exactly once" claim.

### Schema change

Treat an event as a public, long-lived contract. Additive optional fields are usually safer than rename/remove/type/meaning changes. Version a semantic break, define compatibility direction, and test old/new producer-consumer combinations before deployment.

### Retry and replay

A retry policy needs an error classification, bounded attempts, delay/backoff, ordering policy, observability, and terminal route. DLT is a quarantine record, not success. Replay must have authorization, scope, rate control, idempotency, audit trail, and a plan for side effects.

## Timed drills

### Five minutes: duplicate `OrderCreated`

A consumer applies the same event twice after crashing before committing its offset. Explain a durable inbox unique constraint in the same local transaction as the business mutation, the duplicate outcome, the post-commit offset ack, and the test. Do not use an in-memory `Set` as the production answer.

### Ten minutes: hot key and backlog

One customer generates most traffic and its partition lags while other partitions idle. Explain why adding consumers does not split one key's order. Consider key strategy/business ordering, partition count, batching, service time, and whether the aggregate must serialize. Measure per-partition lag before changing topology.

### Fifteen minutes: malformed event after a schema rollout

Define validation, non-retryable classification, DLT metadata, alert threshold, producer rollback/forward fix, compatibility test, and controlled replay after correction. Do not silently drop it or loop it forever.

### Twenty minutes: database write plus event publication

Draw business row + outbox row commit, relay publish, mark-published retry, consumer inbox + business row commit, and offset ack. State duplicate windows and where a Kafka transaction helps or does not help. Link uncertain states to reconciliation rather than a claim of global atomicity.

## Red flags and repairs

| Weak claim | Repair |
|---|---|
| "Kafka keeps events ordered." | Say order is per partition and key design decides partition. |
| "We commit after processing." | Name durable business effect, inbox/unique constraint, and exact ack timing. |
| "Idempotent producer gives exactly once." | Limit it to producer retry behavior; cover consumer and external effects separately. |
| "Put errors in DLT." | Define classification, metadata, owner, alert, and safe replay. |
| "More consumers fix lag." | Check partitions, hot keys, service time, fetch/batch, and downstream capacity. |

## Scorecard

Score 0–2 for **business invariant**, **durable boundary**, **key/order**, **failure/retry**, **proof**, and **operations/security**. An answer is senior-level when it states the guarantee's scope and names what the current repository actually proves.
