# Event Systems Glossary

## Producer

Component that publishes records to a broker/topic/queue.

## Consumer

Component that receives records and applies a business effect.

## Offset

Kafka position of a record inside one partition.

## Partition

An ordered append-only segment of a Kafka topic. Ordering is per partition.

## Consumer group

Consumers sharing work for one topic. One partition is assigned to at most one active consumer in a group.

## Dead-letter topic/queue

A destination for records that cannot be processed after defined attempts.

## Inbox

Consumer-side durable record of processed event IDs, used to make duplicate delivery harmless.

## Outbox

Producer-side database table written with business data in one local transaction, later relayed to the broker.

## Rebalance

Consumer-group assignment change caused by member, subscription, or partition changes. Work near handoff can be redelivered, so consumers need bounded processing and idempotency.

## Consumer lag

Difference between available records and a consumer group's committed progress. Lag is a symptom; per-partition skew, consumer speed, broker health, and downstream capacity explain its cause.

## Exactly-once business effect

A business state change remains correct when a message is redelivered, usually through a durable inbox/unique operation record. It is narrower and different from broker transaction guarantees.

## CDC

Change data capture: reading committed database changes, often from a transaction log, for downstream publication. CDC needs schema, snapshot, ordering, duplicate, and source-load design.
