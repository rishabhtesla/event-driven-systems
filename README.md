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

## Honest scope

The core delivery engine is a deterministic teaching model, not Kafka/RabbitMQ/SQS. The embedded Kafka test is real Kafka. RabbitMQ and SQS runtime labs require Docker or AWS and remain future modules because Docker is not available in this environment.
