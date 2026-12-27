# Chapter 04: Retry and Dead Letter

Retry only transient, understood failures. A poison event should move to DLT after bounded attempts with original payload, event ID, reason and attempt count preserved.

`DeliveryEngine` makes this visible with a retryable exception and `DeadLetter` record. Real Kafka retry topics or RabbitMQ retry queues add delay and durable routing.

## Break/fix

Retry validation failure. Explain wasted capacity and infinite poison-message loops.
