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
