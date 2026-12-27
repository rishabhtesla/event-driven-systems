# Beginner Guide: How to Think About Events

## Event versus command

```text
Command: "Reserve this inventory"       asks a service to do work.
Event:   "InventoryReserved"             states that work already happened.
```

A command can be rejected. An event is a fact, so its meaning should not change after publication.

## Delivery truth

A broker can deliver a message more than once. The goal is usually **at-least-once delivery with exactly-once business effect**, not a vague claim of exactly-once messaging.

```text
producer sends
broker stores
consumer handles business change
consumer records progress/acknowledges
```

A crash between business change and acknowledgment causes redelivery. The consumer must deduplicate using event ID, operation ID or a database inbox record.

## Key and partition

Kafka hashes a record key to choose a partition. Equal keys route to one partition, so records for one key have partition order. Records with different keys can be processed in parallel and have no global order.

## Read source in this order

1. `EventEnvelope`
2. `PartitionedEventLog`
3. `Inbox`
4. `DeliveryEngine`
5. `KafkaOrderPublisher`
6. `KafkaKeyedDeliveryTest`

## Important warnings

- A timeout does not prove send failure.
- Retrying can create duplicates.
- A dead-letter event is not a successful business outcome.
- An event schema is a public compatibility contract.
- Do not put secrets or sensitive payloads in logs/DLT without policy.
