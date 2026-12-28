# Learning 08: Event-Driven Systems

A beginner-oriented event-driven systems textbook. It starts with deterministic delivery semantics, then proves Kafka key/partition ordering using a real embedded Kafka broker. RabbitMQ, SQS and CDC are explained as explicit next steps rather than being falsely represented by in-memory code.

## Start here

1. [BEGINNER_GUIDE.md](BEGINNER_GUIDE.md)
2. [CODE_INDEX.md](CODE_INDEX.md)
3. [GLOSSARY.md](GLOSSARY.md)
4. [ROADMAP.md](ROADMAP.md)

```bash
./scripts/doctor
./scripts/verify-all
```

## Current architecture

```text
EventEnvelope
  -> PartitionedEventLog (deterministic semantics model)
  -> DeliveryEngine
       -> Inbox deduplication
       -> bounded retry
       -> dead-letter record

KafkaOrderPublisher
  -> embedded Kafka broker in tests
  -> same event key routes to one partition
  -> partition offset proves order for that key
```

## Chapters

| Chapter | Main question |
|---|---|
| [01 Delivery semantics](chapters/01-delivery-semantics/README.md) | What does at-least-once delivery mean for business state? |
| [02 Partitioning and ordering](chapters/02-partitioning-ordering/README.md) | What ordering does a message key actually guarantee? |
| [03 Idempotent consumers](chapters/03-idempotent-consumers/README.md) | How are duplicate deliveries made harmless? |
| [04 Retry and DLT](chapters/04-retry-dlt/README.md) | When should a failed event retry or become dead lettered? |
| [05 Transactional outbox](chapters/05-transactional-outbox/README.md) | How does an outbox relay connect DB writes to broker publication? |
| [06 Kafka](chapters/06-kafka/README.md) | How are producer keys, partitions, offsets and consumer groups related? |
| [07 RabbitMQ and SQS](chapters/07-rabbitmq-sqs/README.md) | When do exchanges/queues differ from Kafka log semantics? |
| [08 Schema evolution](chapters/08-schema-evolution/README.md) | How can event contracts change safely? |
| [09 Failure labs](chapters/09-failure-labs/README.md) | Which commit/acknowledgment windows must be tested? |

## Senior offline-first curriculum

The senior sequence adds written design practice only. It deliberately keeps the deterministic in-memory model, the embedded Kafka test, and future broker integrations distinct.

- [Senior curriculum map](SENIOR_CURRICULUM.md): Kafka semantics, exactly-once boundaries, schemas, retry/replay, broker selection, capacity, and scenarios.
- [Senior interview playbook](SENIOR_PLAYBOOK.md): answer structure, timed drills, and red-flag repairs.
- [Senior progress checklist](PROGRESS.md): evidence-based review.
- Guides: [Kafka producer/consumer/rebalances](guides/10-kafka-producer-consumer-rebalances.md), [broker versus business exactly-once](guides/11-broker-vs-business-exactly-once.md), [schema evolution](guides/12-event-schema-evolution.md), [retry/DLT/replay](guides/13-retry-dlt-replay.md), [Kafka/RabbitMQ/SQS/CDC selection](guides/14-broker-and-cdc-selection.md), [capacity/operations/security](guides/15-capacity-operations-security.md), and [senior scenarios](guides/16-senior-event-scenarios.md).

## Honest scope

The core delivery engine is a deterministic teaching model, not Kafka/RabbitMQ/SQS. The embedded Kafka test is real Kafka and only proves keyed producer/partition/offset behavior. It does not implement consumer groups, rebalances, durable inbox/outbox, retry topics, schema registry, broker operations, or a live relay. RabbitMQ, SQS, and CDC runtime labs remain future integrations; no cloud calls or credentials are required for this curriculum.
