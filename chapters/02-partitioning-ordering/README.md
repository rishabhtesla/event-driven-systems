# Chapter 02: Partitioning and Ordering

## Code

- `core/PartitionedEventLog.java`
- `kafka/KafkaOrderPublisher.java`
- `kafka/KafkaKeyedDeliveryTest.java`

Kafka uses key hashing to select a partition. Equal keys have partition order. Different keys may use different partitions and have no total topic order.

The embedded Kafka test produces two records with one order ID, consumes them, and proves same partition plus increasing offsets.

## Break/fix

Use a random key for every event. Explain why per-order ordering disappears.
