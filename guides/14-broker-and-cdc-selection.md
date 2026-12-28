# Guide 14: Kafka, RabbitMQ, SQS, and CDC Selection

> **Format:** written, offline-first comparison. **Current code:** embedded Kafka validates only keyed producer/partition/offset behavior; the in-memory model explains delivery concepts. **Future integration labs:** RabbitMQ requires a local broker/runtime; SQS requires a local emulator or authorized AWS account; CDC requires a supported database and connector. None is added here.

## Outcome

Choose infrastructure from the workflow's delivery, ordering, replay, routing, ownership, and operational constraints. Do not choose a broker by popularity or claim that different systems share identical acknowledgments.

## 14.1 Comparison card

| Concern | Kafka | RabbitMQ | SQS Standard | SQS FIFO | CDC/outbox connector |
|---|---|---|---|---|---|
| Primary shape | Replayable partitioned log | Exchange-to-queue routing/brokered work | Managed at-least-once queue | Managed ordered/deduplicated queue by group | Database-change publication path |
| Ordering | Per partition/key | Queue/consumer semantics; routing and ack behavior matter | Best effort/no strict global order | Per message group with throughput constraints | Source-log/order semantics depend on source/connector |
| Replay | Native retained log/offset reset | Possible by republish or retained design, not log-first | Limited by retention/redrive policy | Limited by retention/dedup rules | Reprocess change history if retained/available |
| Routing | Topics/partitions and consumers | Direct/topic/fanout/headers exchanges | Queue consumers | Queue/message group | Table/change capture to destination |
| Operations focus | Partitions, retention, lag, rebalances | Queues, exchange bindings, prefetch, acknowledgments | Visibility timeout, DLQ, AWS limits | Group IDs, dedup, throughput | Connector state, snapshots, schema/DDL, source load |
| Common fit | Event streams, multiple consumers, replay | Work queues and flexible routing | Simple managed decoupling | Ordered group workflow with constraints | Existing DB change capture when direct publish is unsafe |

This is a decision aid, not a promise that one option gives exactly-once business effects. Every option needs idempotent consumers for at-least-once or ambiguous delivery conditions.

## 14.2 Ask workflow questions first

1. Is the message a command competing for work, or a fact many consumers may replay?
2. Which aggregate/key requires order, and what throughput does that serialization permit?
3. Does a new consumer need history, or only work after subscription?
4. Is flexible routing, delay, request/reply, or priority important?
5. Who runs the broker, controls retention, patches it, and responds to backlog?
6. Does the source database need an outbox or CDC because direct publish has a dual-write gap?
7. What are security/data residency/PII/replay constraints?

For example, a durable audit/event stream with independent analytics consumers favors log/replay semantics. A command fanout/worker routing problem can favor an exchange/queue model. A simple managed queue may be enough when replay is not a requirement. CDC is useful for recording committed database changes but is not a business-event magic wand: table mutations may lack domain intent, snapshots and schema changes need careful handling, and consumers still need idempotency.

## 14.3 CDC and outbox are related but distinct

CDC reads database change logs. An outbox makes an explicit event record part of the business transaction. CDC can publish the outbox table, combining explicit business intent with log-based capture. Publishing arbitrary table updates directly may leak internal schema, produce noisy events, and couple consumers to persistence details.

A future lab must test connector restart, snapshot/bootstrap, transaction ordering, tombstones/deletes, schema/DDL evolution, duplicate delivery, lag, and source database impact. This repository contains no connector configuration.

## 14.4 Selection decision record

Write: **workflow**, **owner**, **delivery guarantee**, **order key**, **replay window**, **routing requirement**, **message size/throughput**, **failure/retry policy**, **security classification**, **operating owner**, **cost/lock-in**, **future test**, and **rejected alternatives**. A decision record prevents a generic "Kafka versus RabbitMQ" answer.

## Interview checkpoint

**Question:** When would you use Kafka instead of RabbitMQ or SQS?

**Answer:** I choose based on the workflow. Kafka fits retained, partitioned event streams where independent consumers and replay matter, accepting partition/key and operations trade-offs. RabbitMQ fits flexible exchange-to-queue routing and work patterns. SQS fits managed queue delivery with visibility-timeout/DLQ constraints, while FIFO trades throughput for ordered message groups. For database changes I consider an explicit outbox, optionally captured by CDC, rather than exposing tables. In every case I design idempotency, retry, security, and operations separately.

## Practice and review

Choose one of: invoice notification, inventory command, audit feed, or data-warehouse projection. Fill a selection record for Kafka, RabbitMQ, SQS, and outbox+CDC. Label runtime validation for all options as a future integration lab unless the exact behavior is already covered by repository tests.
