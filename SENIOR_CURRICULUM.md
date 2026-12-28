# Senior Event-Driven Systems Curriculum

> **Format:** offline-first interview curriculum. The repository contains a deterministic in-memory delivery model and an embedded Kafka test for keyed producer/partition/offset behavior. The guides below are written design and review material. They do not add a live broker, cloud queue, schema registry, CDC connector, credentials, Docker, or external infrastructure dependency.

## Truthful starting point

| Area | Current repository evidence | Not claimed |
|---|---|---|
| Delivery model | `EventEnvelope`, `PartitionedEventLog`, `Inbox`, and `DeliveryEngine` make duplicate/retry/DLT semantics deterministic | A production broker, durable inbox, or multi-replica coordination |
| Kafka | The embedded Kafka test proves same-key partition routing and increasing offsets | Consumer-group/rebalance, transactional relay, retry-topic, or operations integration |
| RabbitMQ and SQS | Existing chapters compare semantics | RabbitMQ runtime, SQS/LocalStack/AWS runtime, credentials, or managed policies |
| Schema | Envelope type/version and version-one event material | A schema registry or compatibility gate |
| Outbox | A written teaching model and cross-repository connection | A durable relay wired to Kafka |

Read the foundation chapters first, especially [delivery semantics](chapters/01-delivery-semantics/README.md), [Kafka](chapters/06-kafka/README.md), [schema evolution](chapters/08-schema-evolution/README.md), and [failure labs](chapters/09-failure-labs/README.md). The senior sequence makes the boundaries and trade-offs explicit.

## Senior map

| Sequence | Guide | Interview outcome | Evidence to produce offline |
|---|---|---|---|
| 10 | [Kafka producer, consumer, group, offset, and rebalance semantics](guides/10-kafka-producer-consumer-rebalances.md) | Explain what a partition and group guarantee, and where they stop | A partition/key/offset failure timeline |
| 11 | [Broker versus business exactly-once](guides/11-broker-vs-business-exactly-once.md) | Separate broker delivery guarantees from durable business effects | An outbox/inbox transaction boundary diagram |
| 12 | [Event schema evolution](guides/12-event-schema-evolution.md) | Evolve contracts safely across independently deployed producers/consumers | A compatibility matrix and change proposal |
| 13 | [Retry, DLT, and replay](guides/13-retry-dlt-replay.md) | Classify failure and make replay deliberate/auditable | A retry policy and replay runbook |
| 14 | [Kafka, RabbitMQ, SQS, and CDC selection](guides/14-broker-and-cdc-selection.md) | Choose delivery infrastructure by semantics and operations | A decision record for one workflow |
| 15 | [Capacity, operations, and security](guides/15-capacity-operations-security.md) | Plan partitions, lag, retention, access, and incident signals | A capacity sheet and alert plan |
| 16 | [Senior event-system scenarios](guides/16-senior-event-scenarios.md) | Defend a design under ambiguous failures | Timed answers with stated assumptions |

## Study rules

1. Start from a business invariant. "Charge once" and "publish once" are not the same invariant.
2. Draw the durable writes and acknowledgments in order. Every gap is a crash/retry window.
3. Name the key/aggregate that requires order. Do not claim topic-wide order.
4. Use **at-least-once delivery with exactly-once business effect** unless you can state a narrower, proven guarantee.
5. Label any Docker, Testcontainers, cloud queue, schema registry, or CDC connector as a future integration lab unless it is already proven by code and tests in this repository.
6. Keep broker-specific mechanics here. The canonical [Spring Microservices Masterclass](../spring-microservices-masterclass/README.md) uses generic outbox/inbox and workflow guidance without duplicating this operational depth.

## Competency ladder

| Level | Evidence |
|---|---|
| Explain | Defines key, partition, offset, group, acknowledgement, and retry without conflating them. |
| Design | Selects delivery, deduplication, schema, and replay policy for a stated workflow. |
| Test | Names a deterministic test and a future integration test for the precise failure window. |
| Operate | Specifies lag/error/DLT/security signals, owner, and first safe response. |
| Challenge | States the cost of more partitions, retention, transactionality, or ordering and the evidence needed to change the design. |

## Cadence

Use one short read session and one separate design session per guide. After guides 10, 12, 14, and 16, repeat a prior answer without notes. Record only defensible progress in [Senior Event Progress](PROGRESS.md).
