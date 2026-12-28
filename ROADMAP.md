# Event Systems Roadmap

## Implemented foundation

- [x] Event envelope and schema version
- [x] Deterministic key/partition model
- [x] Consumer inbox deduplication model
- [x] Bounded retry and DLT model
- [x] Real embedded Kafka producer/key/partition/offset test
- [x] Kafka producer idempotence and acks=all configuration

## Written senior curriculum

- [x] Kafka producer/consumer/group/offset/rebalance semantics guide
- [x] Broker-versus-business exactly-once, schema evolution, and retry/DLT/replay guides
- [x] RabbitMQ/SQS/CDC comparison and capacity/operations/security guide
- [x] Senior interview playbook, scenarios, and progress checklist

These checks describe written, offline-first material only. They do not make a broker, schema registry, relay, consumer group test, cloud queue, or operations stack runnable. See [Senior Curriculum](SENIOR_CURRICULUM.md) for the implementation boundary.

## Next Kafka depth

- [ ] Transactional outbox relay to Kafka
- [ ] Consumer inbox table with database transaction
- [ ] Retry topics and DLT with Spring Kafka
- [ ] Consumer groups and rebalance tests
- [ ] Schema registry / compatibility tests
- [ ] Kafka Streams or Flink consumer

## RabbitMQ and SQS

- [ ] RabbitMQ direct/topic/fanout exchange runtime lab
- [ ] Manual acknowledgement and prefetch
- [ ] Retry queues and dead-letter exchange
- [ ] SQS standard versus FIFO runtime lab
- [ ] Visibility timeout and DLQ

## Delivery

- [ ] Docker Compose broker environment
- [ ] Testcontainers broker tests
- [ ] Metrics for lag, retries, DLT and inbox duplicates
- [ ] CI failure labs
