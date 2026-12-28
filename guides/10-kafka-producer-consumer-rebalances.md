# Guide 10: Kafka Producer, Consumer, Group, Offset, and Rebalance Semantics

> **Format:** written, offline-first guide. **Current code:** an embedded Kafka test proves that same-key records land on one partition with increasing offsets; producer configuration demonstrates `acks=all` and idempotence. **Not implemented by this guide:** a long-running group consumer, rebalance test, transactional producer, broker cluster, or operations environment.

## Outcome

Explain exactly what Kafka ordering, acknowledgments, offsets, and consumer groups guarantee. Design a consumer that survives rebalance and duplicate delivery without turning a committed offset into a false business-success signal.

## 10.1 Producer acknowledgment is a scope, not a business result

A producer sends a record with topic, key, value, headers/metadata, and partition-selection behavior. The key normally determines a partition; equal keys route to the same partition while topology is stable. `acks=0`, `acks=1`, and `acks=all` trade latency and durability confidence. `acks=all` with idempotence reduces duplicate records caused by selected producer retry paths, but it does not prove the caller knows whether a timed-out send was accepted, and it cannot make a database/payment side effect atomic.

Choose a stable business key only when its sequence must serialize. An `orderId` is common for order lifecycle events. A random event ID preserves uniqueness but destroys per-order ordering if used as the partition key.

## 10.2 Partitions define the parallelism boundary

```text
key=order-42 -> partition 3 -> offsets 101, 102, 103 in append order
key=order-77 -> partition 1 -> independent order only within partition 1
```

There is no global topic order. A consumer group assigns a partition to at most one active member in that group. Two groups each consume their own view of a topic. Adding a consumer past the useful partition count leaves members idle. Adding partitions can change key-to-partition mapping for future records; do not assume it preserves all historical key placement or repairs an already-hot aggregate.

## 10.3 Offsets are group progress

An offset identifies a record position within a partition. It is not an application transaction ID or proof an external effect completed. The safe default sequence for a database-backed consumer is:

```text
poll record
-> validate / claim event ID in durable inbox
-> apply local business write in same DB transaction
-> commit DB transaction
-> commit/ack group offset
```

A crash before offset commit can redeliver a record whose business effect already committed. The inbox/unique constraint makes that repeat harmless. A crash after an early offset commit can lose the business effect. This is why "commit after processing" must mean after a durable effect, not after a Java method returns.

## 10.4 Rebalance is normal failure handling

A rebalance changes partition assignment when membership, subscription, or partition count changes. A consumer must stop processing revoked partitions, bound in-flight work, commit only safe progress, and release resources. Work near revocation can be redelivered; design for it instead of treating rebalance as a rare outage.

| Concern | Design question |
|---|---|
| Poll cadence | Can processing exceed the allowed interval and trigger removal? |
| In-flight batch | How many records can be safely unfinished/redelivered? |
| Revocation | Do listeners stop accepting new work before committing safe offsets? |
| Cooperative behavior | Does the client/version support incremental handoff, and how is it tested? |
| Static membership | Does stable identity reduce unnecessary churn without hiding actual failures? |
| Backpressure | What happens when downstream DB/API is slow: pause, retry, shed, or DLT? |

Future integration lab: test shutdown, consumer pause, rebalance during a database transaction, and restart with real client settings. The current embedded test does not claim this coverage.

## 10.5 Consumer implementation questions

Keep poll-loop work bounded. Separate deserialization/validation from retryable business failures. Preserve event ID, type/version, key, topic/partition/offset, attempt, and correlation metadata in logs or inbox records under the data policy. Never use offset alone as a global deduplication key; `(topic, partition, offset)` changes meaning across environments and does not identify a semantic event replay.

## Interview checkpoint

**Question:** What happens when a consumer crashes after updating its database but before committing the Kafka offset?

**Answer:** The group can receive the record again because the offset did not advance. I make the business mutation and durable inbox/event-ID claim one local transaction, so the redelivery sees the existing claim and does not repeat the business effect. I commit the offset only after that transaction commits. I test that crash window and monitor duplicate/inbox-conflict rates. The offset is progress for the group, not business idempotency by itself.

## Practice and review

Draw one partition with offsets 10–12 and a rebalance after offset 11's database commit but before its offset commit. Mark each possible restart result. Then explain why adding four consumers cannot parallelize a single hot `orderId` key.
