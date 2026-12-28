# Senior Event-Driven Systems Progress

Check a box only when you can draw the sequence, name the failure window, and state the test/metric. Written guides do not mark a broker or cloud integration as implemented.

## Ground truth

- [ ] I can distinguish the deterministic in-memory teaching model from the real embedded Kafka producer/key/partition/offset test.
- [ ] I can distinguish a durable production inbox from the repository's in-memory model.
- [ ] I have read [the senior map](SENIOR_CURRICULUM.md) and chosen a workflow to use for all exercises.

## Guide 10: Kafka semantics

- [ ] I can explain producer acknowledgments, idempotence scope, keys, partitions, offsets, and group assignment.
- [ ] I can draw rebalance/revocation and identify possible redelivery.
- [ ] I know why consumer concurrency cannot exceed useful partition work and why a hot key remains serial.

## Guide 11: exactly-once boundaries

- [ ] I can separate Kafka read-process-write semantics from exactly-once business effect.
- [ ] I have drawn outbox, relay retry, inbox, business commit, and offset-ack windows.
- [ ] I can explain why an external HTTP call/payment needs idempotency and reconciliation.

## Guide 12: schema evolution

- [ ] I have a compatibility matrix for old/new producer and consumer versions.
- [ ] I can classify additive, rename, removal, type, and semantic changes.
- [ ] I can state the future registry/contract-test evidence without claiming it is installed.

## Guide 13: retry and replay

- [ ] I can classify transient, permanent, unsupported-schema, and poison failures.
- [ ] I have written bounded retries, DLT metadata, alerting, and a controlled replay plan.
- [ ] I can explain how retry ordering affects one aggregate's sequence.

## Guide 14: technology selection

- [ ] I can choose Kafka, RabbitMQ, SQS Standard/FIFO, or CDC for a stated workflow and constraints.
- [ ] I can label all non-Kafka runtime labs as future integrations in this repository.

## Guide 15: operations/security

- [ ] I can estimate throughput/retention/partition needs and list lag/error signals.
- [ ] I have an access, encryption, secret, PII, and audit-policy discussion without including secret values.
- [ ] I can distinguish scaling consumer count from solving an ordering or downstream bottleneck.

## Guide 16: scenarios

- [ ] I completed each timed scenario in [Senior Event Scenarios](guides/16-senior-event-scenarios.md).
- [ ] I can name an alternative and evidence that would change my choice.
- [ ] I avoid broad "exactly once" claims in every answer.

## Evidence log

For every completed guide, write: **workflow**, **business invariant**, **event ID**, **order key**, **durable writes**, **ack point**, **duplicate response**, **schema policy**, **retry terminal path**, **metrics**, **security boundary**, and **future integration test**. Revisit it after one day, one week, and one month.
