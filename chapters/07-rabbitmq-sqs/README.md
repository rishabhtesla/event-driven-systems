# Chapter 07: RabbitMQ and SQS

Kafka is a replayable partitioned log. RabbitMQ is a broker with exchanges routing messages to queues. SQS is an AWS managed queue with visibility timeout and at-least-once standard delivery; FIFO adds ordering/deduplication constraints.

| Need | Typical fit |
|---|---|
| Replayable ordered event stream | Kafka |
| Flexible routing/work queues | RabbitMQ |
| Managed AWS queue | SQS |

RabbitMQ runtime lab requires Docker; SQS runtime lab requires LocalStack or AWS. Neither is falsely simulated here. The semantics lessons and exercises prepare the later runtime environment.

## Break/fix

Treat SQS visibility timeout as an acknowledgement. Explain how a slow consumer can receive the same message again when visibility expires.
