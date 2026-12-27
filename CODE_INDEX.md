# Event Systems Code Index

| Concept | Source | Tests |
|---|---|---|
| Event metadata | `core/EventEnvelope.java` | `DeliverySemanticsTest` |
| Key to partition mapping | `core/PartitionedEventLog.java` | partition test |
| Consumer deduplication | `core/Inbox.java` | duplicate delivery test |
| Retry/DLT policy | `core/DeliveryEngine.java` | retry/DLT test |
| Kafka producer settings | `config/KafkaProducerConfiguration.java` | embedded Kafka test |
| Kafka keyed publishing | `kafka/KafkaOrderPublisher.java` | `KafkaKeyedDeliveryTest` |
| Real Kafka partition ordering | embedded broker | `KafkaKeyedDeliveryTest` |
